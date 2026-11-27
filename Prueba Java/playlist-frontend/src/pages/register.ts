import { AuthService } from '../services/auth.service';
import { navigate } from '../services/router';

export function renderRegister(container: HTMLElement): void {
  container.innerHTML = `
    <div class="auth-wrapper">
      <div class="auth-card">
        <div class="auth-logo">🎵</div>
        <h1 class="auth-title">Crear cuenta</h1>
        <p class="auth-subtitle">Regístrate para gestionar tus playlists</p>

        <div id="register-error" class="alert alert-error" style="display:none"></div>
        <div id="register-success" class="alert alert-success" style="display:none"></div>

        <form id="register-form" novalidate>
          <div class="form-group">
            <label for="reg-username">Usuario</label>
            <input type="text" id="reg-username" class="form-control" placeholder="Tu nombre de usuario" required />
          </div>
          <div class="form-group">
            <label for="reg-email">Email</label>
            <input type="email" id="reg-email" class="form-control" placeholder="tu@email.com" required />
          </div>
          <div class="form-group">
            <label for="reg-password">Contraseña</label>
            <input type="password" id="reg-password" class="form-control" placeholder="Mínimo 6 caracteres" required />
          </div>
          <button type="submit" class="btn btn-primary btn-full" id="register-btn">
            Crear cuenta
          </button>
        </form>

        <div class="auth-footer">
          <p>¿Ya tienes cuenta? <a href="#/login">Inicia sesión</a></p>
        </div>
      </div>
    </div>
  `;

  const form = document.getElementById('register-form') as HTMLFormElement;
  const errorDiv = document.getElementById('register-error') as HTMLDivElement;
  const successDiv = document.getElementById('register-success') as HTMLDivElement;
  const btn = document.getElementById('register-btn') as HTMLButtonElement;

  form.addEventListener('submit', async (e) => {
    e.preventDefault();
    const username = (document.getElementById('reg-username') as HTMLInputElement).value.trim();
    const email = (document.getElementById('reg-email') as HTMLInputElement).value.trim();
    const password = (document.getElementById('reg-password') as HTMLInputElement).value;

    errorDiv.style.display = 'none';
    successDiv.style.display = 'none';

    if (!username || !email || !password) {
      errorDiv.textContent = 'Todos los campos son obligatorios';
      errorDiv.style.display = 'block';
      return;
    }

    btn.disabled = true;
    btn.textContent = 'Registrando...';

    try {
      await AuthService.register({ username, email, password });
      successDiv.textContent = '¡Cuenta creada! Redirigiendo al login...';
      successDiv.style.display = 'block';
      setTimeout(() => navigate('#/login'), 2000);
    } catch (err: unknown) {
      const msg = err instanceof Error ? err.message : 'Error al registrar';
      errorDiv.textContent = msg;
      errorDiv.style.display = 'block';
      btn.disabled = false;
      btn.textContent = 'Crear cuenta';
    }
  });
}
