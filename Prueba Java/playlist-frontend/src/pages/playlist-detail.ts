import { PlaylistService } from '../services/playlist.service';
import type { Lista } from '../models/types';

export function renderPlaylistDetail(
  container: HTMLElement,
  nombre: string,
  onBack: () => void
): void {
  container.innerHTML = `
    <div class="app-layout">
      <header class="app-header">
        <div class="header-left">
          <button class="btn btn-secondary btn-sm" id="back-btn">← Volver</button>
          <span class="app-logo">🎵</span>
          <h1 class="app-title">Detalle de lista</h1>
        </div>
      </header>

      <main class="app-main">
        <div id="detail-container">
          <div class="spinner"><div class="spinner-circle"></div></div>
        </div>
      </main>
    </div>
  `;

  document.getElementById('back-btn')!.addEventListener('click', onBack);

  loadDetail(nombre);
}

async function loadDetail(nombre: string): Promise<void> {
  const detailContainer = document.getElementById('detail-container')!;

  try {
    const lista: Lista = await PlaylistService.getByName(nombre);

    detailContainer.innerHTML = `
      <div class="detail-header">
        <div class="detail-cover">🎵</div>
        <div class="detail-info">
          <span class="detail-type">Lista de Reproducción</span>
          <h2 class="detail-title">${escapeHtml(lista.nombre)}</h2>
          <p class="detail-desc">${escapeHtml(lista.descripcion || 'Sin descripción')}</p>
          <span class="detail-count">${lista.canciones?.length ?? 0} canciones</span>
        </div>
      </div>

      <div class="songs-table-wrapper">
        ${lista.canciones && lista.canciones.length > 0
          ? `<table class="songs-table">
              <thead>
                <tr>
                  <th>#</th>
                  <th>Título</th>
                  <th>Artista</th>
                  <th>Álbum</th>
                  <th>Año</th>
                  <th>Género</th>
                </tr>
              </thead>
              <tbody>
                ${lista.canciones.map((c, i) => `
                  <tr>
                    <td class="song-num">${i + 1}</td>
                    <td class="song-title">${escapeHtml(c.titulo || '-')}</td>
                    <td>${escapeHtml(c.artista || '-')}</td>
                    <td>${escapeHtml(c.album || '-')}</td>
                    <td>${escapeHtml(c.anno || '-')}</td>
                    <td><span class="genre-badge">${escapeHtml(c.genero || '-')}</span></td>
                  </tr>
                `).join('')}
              </tbody>
            </table>`
          : `<div class="empty-state">
               <div class="empty-icon">🎵</div>
               <h3>Esta lista no tiene canciones</h3>
             </div>`
        }
      </div>
    `;
  } catch (err: unknown) {
    const msg = err instanceof Error ? err.message : 'Error al cargar la lista';
    detailContainer.innerHTML = `<div class="alert alert-error">${escapeHtml(msg)}</div>`;
  }
}

function escapeHtml(str: string): string {
  return str.replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;').replace(/"/g, '&quot;');
}
