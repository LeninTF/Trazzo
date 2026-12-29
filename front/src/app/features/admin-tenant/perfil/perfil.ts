import { Component, effect, inject, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { firstValueFrom } from 'rxjs';
import { PerfilBase, DatosPersonales } from '../../../shared/perfil/perfil-base';
import { ApiService } from '../../../api/services/api.service';
import { ToastService } from '../../../services/toast.service';
import { RoleService } from '../../../services/role.service';
import { logRejection } from '../../../shared/log-rejection';

@Component({
  selector: 'app-perfil',
  imports: [FormsModule],
  templateUrl: '../../../shared/perfil/perfil.html',
  styleUrl: '../../../shared/perfil/perfil.css',
})
export class Perfil extends PerfilBase implements OnInit {
  private readonly api = inject(ApiService);
  private readonly toastService = inject(ToastService);
  private readonly roleService = inject(RoleService);

  override usuario: DatosPersonales = {
    nombres: '', apellidos: '', email: '', telefono: '',
    dni: '', rol: '', sede: '', area: '', fechaIngreso: '', img_url: '',
  };
  private userId = 0;

  constructor() {
    super();
    effect(() => {
      this.roleService.role();
      if (this.loaded) {
        this.cargarUsuario().catch(logRejection);
      }
    });
  }

  ngOnInit(): void {
    this.cargarUsuario().catch(logRejection);
  }

  async cargarUsuario(): Promise<void> {
    this.loading.set(true);
    this.error.set('');
    try {
      const u = await firstValueFrom(this.api.users.getMe());
      this.userId = u.id;
      const p = u.persona;
      this.usuario = {
        nombres: p.name ?? '',
        apellidos: `${p.father_surname ?? ''} ${p.mother_surname ?? ''}`.trim(),
        email: u.email ?? '',
        telefono: u.phone ?? '',
        dni: p.document_value ?? '',
        rol: u.rol?.name ?? '',
        sede: u.sedes[0]?.nombre ?? '',
        area: u.areas[0]?.nombre ?? '',
        fechaIngreso: u.created_at ? new Date(u.created_at).toLocaleDateString('es-PE') : '',
        img_url: p.img_url ?? '',
      };
      this.fotoPreview = this.usuario.img_url || null;
      this.roleService.setUserInfo(`${p.name} ${p.father_surname}`.trim(), u.email ?? '');
    } catch {
      this.error.set('No se pudieron cargar los datos del perfil. Verifica tu conexión e intenta nuevamente.');
    } finally {
      this.loading.set(false);
      this.loaded = true;
    }
  }

  override async subirFoto(): Promise<void> {
    if (!this.selectedFile) return;
    this.fotoSubiendo.set(true);
    this.limpiarMensajes();
    try {
      const b64 = await new Promise<string>((resolve, reject) => {
        const reader = new FileReader();
        reader.onload = () => resolve(reader.result as string);
        reader.onerror = () => reject(reader.error ?? new Error('No se pudo leer la imagen.'));
        reader.readAsDataURL(this.selectedFile!);
      });
      const target = this.editando ? this.usuarioEdit : this.usuario;
      target.img_url = b64;
      this.fotoPreview = b64;
      this.selectedFile = null;
      this.toastService.success('Foto de perfil actualizada correctamente.');
    } catch {
      this.mensajeError = 'No se pudo leer la imagen. Intenta nuevamente.';
    } finally {
      this.fotoSubiendo.set(false);
    }
  }

  override guardarCambios(): void {
    if (!this.usuarioEdit.nombres.trim() || !this.usuarioEdit.apellidos.trim()) {
      this.mensajeError = 'Nombres y apellidos son obligatorios.';
      return;
    }
    if (!/^[^\s@]+@[^\s@][^\s@.]*\.[^\s@]+$/.test(this.usuarioEdit.email)) {
      this.mensajeError = 'Correo electrónico inválido.';
      return;
    }

    const apellidos = this.usuarioEdit.apellidos.split(' ');
    this.guardando.set(true);
    this.limpiarMensajes();
    firstValueFrom(this.api.users.patchMe({
      phone: this.usuarioEdit.telefono || null,
      img_url: this.usuarioEdit.img_url || null,
      email: this.usuarioEdit.email,
      persona: {
        name: this.usuarioEdit.nombres,
        father_surname: apellidos[0] ?? '',
        mother_surname: apellidos.slice(1).join(' ') || undefined,
      },
    })).then(() => {
      this.usuario = { ...this.usuarioEdit };
      this.editando = false;
      this.toastService.success('Datos actualizados correctamente.');
    }).catch(() => {
      this.mensajeError = 'Error al guardar cambios.';
    }).finally(() => {
      this.guardando.set(false);
    });
  }

  override guardarPassword(): void {
    this.errorPasswordActual = '';
    this.errorPasswordNueva = '';
    this.errorPasswordConfirmar = '';

    if (!this.passwordActual) {
      this.errorPasswordActual = 'Ingrese su contraseña actual.';
      return;
    }
    if (this.passwordNueva.length < 6) {
      this.errorPasswordNueva = 'Debe tener al menos 6 caracteres.';
      return;
    }
    if (this.passwordNueva !== this.passwordConfirmar) {
      this.errorPasswordConfirmar = 'Las contraseñas no coinciden.';
      return;
    }

    firstValueFrom(this.api.users.changePassword(this.userId, {
      current_password: this.passwordActual,
      new_password: this.passwordNueva,
    })).then(() => {
      this.passwordActual = '';
      this.passwordNueva = '';
      this.passwordConfirmar = '';
      this.mostrarCambiarPassword = false;
      this.toastService.success('Contraseña actualizada correctamente.');
    }).catch(() => {
      this.errorPasswordActual = 'Contraseña actual incorrecta.';
    });
  }
}
