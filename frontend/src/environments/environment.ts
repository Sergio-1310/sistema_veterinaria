const configurada = document.querySelector<HTMLMetaElement>('meta[name="huellitas-api"]')?.content || '/api';
const base = new URL(configurada, window.location.origin);
export const environment = { api: base.href.replace(/\/$/, '') } as const;

export function esRecursoApi(url: string): boolean {
  const destino = new URL(url, document.baseURI);
  return destino.origin === base.origin && destino.pathname.startsWith(base.pathname.replace(/\/$/, '') + '/');
}
