// Small shared helpers

export const $ = (id) => document.getElementById(id);

export function countWords(text) {
  const t = (text || '').trim();
  return t ? t.split(/\s+/).length : 0;
}

export function readingMinutes(words) {
  return Math.max(1, Math.ceil(words / 200));
}

export async function copyToClipboard(text, button, label) {
  try {
    await navigator.clipboard.writeText(text);
    button.textContent = 'Copied!';
  } catch (e) {
    button.textContent = 'Copy failed';
  }
  setTimeout(() => { button.textContent = label; }, 1500);
}

export function saveBlob(blob, filename) {
  const url = URL.createObjectURL(blob);
  const a = document.createElement('a');
  a.href = url;
  a.download = filename;
  document.body.appendChild(a);
  a.click();
  a.remove();
  // Revoking the URL immediately can cancel the download in some browsers
  setTimeout(() => URL.revokeObjectURL(url), 10000);
}
