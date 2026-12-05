// DOM updates only. No network calls and no app state in this file.
import { $, countWords, readingMinutes } from './utils.js';

let timerId = null;

export function showTab(which) {
  const doc = which === 'doc';
  $('docPanel').classList.toggle('active', doc);
  $('trPanel').classList.toggle('active', !doc);
  $('tabDoc').classList.toggle('active', doc);
  $('tabTr').classList.toggle('active', !doc);
}

export function setStep(n, state = '') {
  const el = $('s' + n);
  el.className = 'step' + (state ? ' ' + state : '');
  el.querySelector('.dot').textContent =
    state === 'done' ? '\u2713' : state === 'error' ? '!' : String(n);
}

export function setStatus(text) {
  $('status').textContent = text;
}

export function startTimer() {
  const start = Date.now();
  clearInterval(timerId);
  timerId = setInterval(() => {
    const s = Math.floor((Date.now() - start) / 1000);
    setStatus('Working... elapsed ' + Math.floor(s / 60) + ':' + String(s % 60).padStart(2, '0'));
  }, 500);
}

export function stopTimer() {
  clearInterval(timerId);
  timerId = null;
}

export function clearError() {
  const box = $('error');
  box.className = 'error-box';
  box.textContent = '';
}

export function showError(message, onRetry) {
  const box = $('error');
  box.textContent = 'Error: ' + message;
  if (onRetry) {
    const btn = document.createElement('button');
    btn.className = 'btn secondary';
    btn.type = 'button';
    btn.textContent = 'Retry';
    btn.onclick = onRetry;
    box.appendChild(btn);
  }
  box.classList.add('show');
}

export function setConvertBusy(busy) {
  $('go').disabled = busy;
}

export function setDocumentActionsEnabled(enabled) {
  $('pdfBtn').disabled = !enabled;
  $('copyDoc').disabled = !enabled;
  $('printBtn').disabled = !enabled;
}

export function setPdfBusy(busy) {
  const btn = $('pdfBtn');
  btn.disabled = busy;
  btn.textContent = busy ? 'Preparing PDF...' : 'Download PDF';
}

export function showDocumentPlaceholder(text) {
  $('doc').style.display = 'none';
  $('docPlaceholder').style.display = 'block';
  $('docPlaceholder').textContent = text;
}

export function showDocument(html) {
  $('doc').innerHTML = html;               // the server escapes raw HTML
  $('doc').style.display = 'block';
  $('docPlaceholder').style.display = 'none';
}

export function showTranscript(transcript) {
  $('transcript').textContent = transcript;

  const words = countWords(transcript);
  const chips = $('chips');
  chips.innerHTML = '';
  [words.toLocaleString() + ' words', '~' + readingMinutes(words) + ' min read'].forEach((label) => {
    const chip = document.createElement('span');
    chip.className = 'chip';
    chip.textContent = label;
    chips.appendChild(chip);
  });

  $('result').classList.add('show');
}

export function resetUI() {
  clearError();
  $('result').classList.remove('show');
  $('doc').innerHTML = '';
  $('transcript').textContent = '';
  showDocumentPlaceholder('Writing your document...');
  setDocumentActionsEnabled(false);
  [1, 2, 3].forEach((n) => setStep(n, ''));
  $('steps').classList.add('show');
  $('status').classList.add('show');
  showTab('doc');
}
