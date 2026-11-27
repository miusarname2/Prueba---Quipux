import { PlaylistService } from '../services/playlist.service';
import { AuthService } from '../services/auth.service';
import { navigate } from '../services/router';
import type { Lista, Cancion } from '../models/types';
import { renderPlaylistDetail } from './playlist-detail';

export function renderPlaylists(container: HTMLElement): void {
  if (!AuthService.isAuthenticated()) {
    navigate('#/login');
    return;
  }

  container.innerHTML = `
    <div class="app-layout">
      <header class="app-header">
        <div class="header-left">
          <span class="app-logo">🎵</span>
          <h1 class="app-title">Playlist Manager</h1>
        </div>
        <div class="header-right">
          <span class="username-badge">👤 ${escapeHtml(AuthService.getUsername() || '')}</span>
          <button class="btn btn-secondary btn-sm" id="logout-btn">Cerrar sesión</button>
        </div>
      </header>

      <main class="app-main">
        <div class="page-header">
          <h2>Mis listas de reproducción</h2>
          <button class="btn btn-primary" id="new-playlist-btn">+ Nueva lista</button>
        </div>

        <div id="alert-container"></div>

        <!-- Formulario de nueva lista (oculto por defecto) -->
        <div id="new-playlist-form" class="form-card" style="display:none">
          <h3>Nueva lista de reproducción</h3>
          <div class="form-group">
            <label>Nombre *</label>
            <input type="text" id="new-nombre" class="form-control" placeholder="Ej: Mi lista de Rock" />
          </div>
          <div class="form-group">
            <label>Descripción</label>
            <textarea id="new-descripcion" class="form-control" rows="2"
              placeholder="Descripción de la lista"></textarea>
          </div>

          <div id="songs-container">
            <h4 style="margin-bottom:12px; color: var(--spotify-light-gray)">Canciones</h4>
            <div id="songs-list"></div>
            <button class="btn btn-secondary btn-sm" id="add-song-btn" style="margin-top:8px">
              + Agregar canción
            </button>
          </div>

          <div class="form-actions">
            <button class="btn btn-primary" id="save-playlist-btn">Guardar lista</button>
            <button class="btn btn-secondary" id="cancel-playlist-btn">Cancelar</button>
          </div>
        </div>

        <!-- Lista de playlists -->
        <div id="playlists-container">
          <div class="spinner"><div class="spinner-circle"></div></div>
        </div>
      </main>
    </div>
  `;

  document.getElementById('logout-btn')!.addEventListener('click', () => {
    AuthService.logout();
    navigate('#/login');
  });

  document.getElementById('new-playlist-btn')!.addEventListener('click', () => {
    const form = document.getElementById('new-playlist-form')!;
    form.style.display = form.style.display === 'none' ? 'block' : 'none';
  });

  document.getElementById('cancel-playlist-btn')!.addEventListener('click', () => {
    document.getElementById('new-playlist-form')!.style.display = 'none';
    clearForm();
  });

  document.getElementById('add-song-btn')!.addEventListener('click', () => {
    addSongRow();
  });

  document.getElementById('save-playlist-btn')!.addEventListener('click', () => {
    savePlaylist(container);
  });

  loadPlaylists(container);
}

function addSongRow(): void {
  const songsList = document.getElementById('songs-list')!;
  const row = document.createElement('div');
  row.className = 'song-row';
  row.innerHTML = `
    <div class="song-fields">
      <input type="text" class="form-control song-titulo" placeholder="Título *" />
      <input type="text" class="form-control song-artista" placeholder="Artista" />
      <input type="text" class="form-control song-album" placeholder="Álbum" />
      <input type="text" class="form-control song-anno" placeholder="Año" />
      <input type="text" class="form-control song-genero" placeholder="Género" />
      <button class="btn-remove-song" title="Eliminar canción">✕</button>
    </div>
  `;
  row.querySelector('.btn-remove-song')!.addEventListener('click', () => row.remove());
  songsList.appendChild(row);
}

function getSongs(): Cancion[] {
  const rows = document.querySelectorAll('.song-row');
  return Array.from(rows).map((row) => ({
    titulo: (row.querySelector('.song-titulo') as HTMLInputElement).value.trim(),
    artista: (row.querySelector('.song-artista') as HTMLInputElement).value.trim(),
    album: (row.querySelector('.song-album') as HTMLInputElement).value.trim(),
    anno: (row.querySelector('.song-anno') as HTMLInputElement).value.trim(),
    genero: (row.querySelector('.song-genero') as HTMLInputElement).value.trim(),
  }));
}

function clearForm(): void {
  (document.getElementById('new-nombre') as HTMLInputElement).value = '';
  (document.getElementById('new-descripcion') as HTMLTextAreaElement).value = '';
  document.getElementById('songs-list')!.innerHTML = '';
}

async function savePlaylist(container: HTMLElement): Promise<void> {
  const nombre = (document.getElementById('new-nombre') as HTMLInputElement).value.trim();
  const descripcion = (document.getElementById('new-descripcion') as HTMLTextAreaElement).value.trim();

  if (!nombre) {
    showAlert('El nombre de la lista es obligatorio', 'error');
    return;
  }

  const lista: Lista = { nombre, descripcion, canciones: getSongs() };

  try {
    await PlaylistService.create(lista);
    showAlert(`Lista "${nombre}" creada exitosamente`, 'success');
    document.getElementById('new-playlist-form')!.style.display = 'none';
    clearForm();
    loadPlaylists(container);
  } catch (err: unknown) {
    const msg = err instanceof Error ? err.message : 'Error al crear la lista';
    showAlert(msg, 'error');
  }
}

async function loadPlaylists(container: HTMLElement): Promise<void> {
  const listContainer = document.getElementById('playlists-container')!;
  listContainer.innerHTML = '<div class="spinner"><div class="spinner-circle"></div></div>';

  try {
    const listas = await PlaylistService.getAll();

    if (listas.length === 0) {
      listContainer.innerHTML = `
        <div class="empty-state">
          <div class="empty-icon">🎵</div>
          <h3>No tienes listas de reproducción</h3>
          <p>Crea tu primera lista haciendo clic en "Nueva lista"</p>
        </div>
      `;
      return;
    }

    listContainer.innerHTML = `
      <div class="playlists-grid">
        ${listas.map((lista) => renderPlaylistCard(lista)).join('')}
      </div>
    `;

    listContainer.querySelectorAll('.playlist-card').forEach((card) => {
      const nombre = card.getAttribute('data-nombre')!;

      card.querySelector('.btn-view')!.addEventListener('click', () => {
        renderPlaylistDetail(container, nombre, () => renderPlaylists(container));
      });

      card.querySelector('.btn-delete')!.addEventListener('click', async (e) => {
        e.stopPropagation();
        if (!confirm(`¿Eliminar la lista "${nombre}"?`)) return;
        try {
          await PlaylistService.delete(nombre);
          showAlert(`Lista "${nombre}" eliminada`, 'success');
          loadPlaylists(container);
        } catch (err: unknown) {
          const msg = err instanceof Error ? err.message : 'Error al eliminar';
          showAlert(msg, 'error');
        }
      });
    });
  } catch (err: unknown) {
    const msg = err instanceof Error ? err.message : 'Error al cargar listas';
    listContainer.innerHTML = `<div class="alert alert-error">${escapeHtml(msg)}</div>`;
  }
}

function renderPlaylistCard(lista: Lista): string {
  return `
    <div class="playlist-card" data-nombre="${escapeHtml(lista.nombre)}">
      <div class="playlist-card-icon">🎵</div>
      <div class="playlist-card-info">
        <h3 class="playlist-card-name">${escapeHtml(lista.nombre)}</h3>
        <p class="playlist-card-desc">${escapeHtml(lista.descripcion || '')}</p>
        <span class="playlist-card-count">${lista.canciones?.length ?? 0} canciones</span>
      </div>
      <div class="playlist-card-actions">
        <button class="btn btn-secondary btn-sm btn-view">Ver detalle</button>
        <button class="btn btn-danger btn-sm btn-delete">Eliminar</button>
      </div>
    </div>
  `;
}

function showAlert(msg: string, type: 'success' | 'error'): void {
  const alertContainer = document.getElementById('alert-container')!;
  alertContainer.innerHTML = '';
  const div = document.createElement('div');
  div.className = `alert alert-${type}`;
  div.textContent = msg;
  alertContainer.appendChild(div);
  setTimeout(() => { alertContainer.innerHTML = ''; }, 4000);
}

function escapeHtml(str: string): string {
  return str.replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;').replace(/"/g, '&quot;');
}
