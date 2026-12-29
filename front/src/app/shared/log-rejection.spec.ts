import { logRejection } from './log-rejection';

describe('logRejection', () => {
  it('registra el motivo del rechazo', async () => {
    const spy = spyOn(console, 'error');
    const err = new Error('chunk no disponible');

    await Promise.reject(err).catch(logRejection);

    expect(spy).toHaveBeenCalledOnceWith('Operación asíncrona fallida', err);
  });
});
