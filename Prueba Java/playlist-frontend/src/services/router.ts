type RouteHandler = () => void;

const routes: Record<string, RouteHandler> = {};

export function registerRoute(hash: string, handler: RouteHandler): void {
  routes[hash] = handler;
}

export function navigate(hash: string): void {
  window.location.hash = hash;
}

export function initRouter(): void {
  const handleRoute = () => {
    const hash = window.location.hash || '#/';
    const handler = routes[hash] || routes['#/404'] || routes['#/'];
    if (handler) handler();
  };

  window.addEventListener('hashchange', handleRoute);
  handleRoute();
}
