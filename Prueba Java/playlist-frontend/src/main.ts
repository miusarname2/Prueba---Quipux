import { registerRoute, initRouter, navigate } from './services/router';
import { AuthService } from './services/auth.service';
import { renderLogin } from './pages/login';
import { renderRegister } from './pages/register';
import { renderPlaylists } from './pages/playlists';
import './styles/main.css';

const app = document.getElementById('app')!;

registerRoute('#/', () => {
  if (AuthService.isAuthenticated()) {
    navigate('#/playlists');
  } else {
    navigate('#/login');
  }
});

registerRoute('#/login', () => renderLogin(app));
registerRoute('#/register', () => renderRegister(app));
registerRoute('#/playlists', () => renderPlaylists(app));
registerRoute('#/404', () => {
  app.innerHTML = `
    <div class="auth-wrapper">
      <div class="auth-card" style="text-align:center">
        <div style="font-size:4rem">🎵</div>
        <h2>Página no encontrada</h2>
        <a href="#/login" class="btn btn-primary" style="margin-top:16px;display:inline-block">Ir al inicio</a>
      </div>
    </div>
  `;
});

initRouter();
