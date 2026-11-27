import { AuthService } from '../services/auth.service';
import { navigate } from '../services/router';

export function renderLogin(container: HTMLElement): void {
  container.innerHTML = `
    <div class="auth-wrapper">
      <div class="auth-card">
        <div class="auth-logo">🎵</div>
        <h1 class="auth-title">Playlist Manager</h1>
        <p class="auth-subtitle">Inicia sesión para continuar</p>

        <div id="login-error" class="alert alert-error" style="display:none"></div>

        <form id="login-form" novalidate>
          <div class="form-group">
            <label for="username">Usuario</label>
            <input
              type="text"
              id="username"
              class="form-control"
              placeholder="Ej: admin"
              autocomplete="username"
              required
            />
          </div>
          <div class="form-group">
            <label for="password">Contraseña</label>
            <input
              type="password"
              id="password"
              class="form-control"
              placeholder="Ej: admin123"
              autocomplete="current-password"
              required
            />
          </div>
          <button type="submit" class="btn btn-primary btn-full" id="login-btn">
            Iniciar Sesión
          </button>
        </form>

        <div class="auth-footer">
          <p>¿No tienes cuenta? <a href="#/register">Regístrate</a></p>
          <div class="default-creds">
            <small>Credenciales por defecto:</small>
            <small><strong>admin</strong> / <strong>admin123</strong></small>
          </div>
        </div>
      </div>
    </div>
  `;

  const form = document.getElementById('login-form') as HTMLFormElement;
  const errorDiv = document.getElementById('login-error') as HTMLDivElement;
  const loginBtn = document.getElementById('login-btn') as HTMLButtonElement;

  form.addEventListener('submit', async (e) => {
    e.preventDefault();
    const username = (document.getElementById('username') as HTMLInputElement).value.trim();
    const password = (document.getElementById('password') as HTMLInputElement).value;

    if (!username || !password) {
      showError(errorDiv, 'Por favor completa todos los campos');
      return;
    }

    loginBtn.disabled = true;
    loginBtn.textContent = 'Iniciando sesión...';
    errorDiv.style.display = 'none';

    try {
      const response = await AuthService.login({ username, password });
      AuthService.saveToken(response.token, response.username);
      navigate('#/playlists');
    } catch (err: unknown) {
      const msg = err instanceof Error ? err.message : 'Error de autenticación';
      showError(errorDiv, msg);
      loginBtn.disabled = false;
      loginBtn.textContent = 'Iniciar Sesión';
    }
  });
}

function showError(el: HTMLElement, msg: string): void {
  el.textContent = msg;
  el.style.display = 'block';
}
