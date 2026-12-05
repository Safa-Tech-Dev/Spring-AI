// Application entry point: holds the state and wires events to the API and the UI
import { transcribe, generateDocument, fetchPdf } from './api.js';
import * as ui from './ui.js';
import { $, copyToClipboard, saveBlob } from './utils.js';

const state = { transcript: '', markdown: '' };

async function makeDocument() {
  ui.clearError();
  ui.setConvertBusy(true);
  ui.setStep(2, 'active');
  ui.showDocumentPlaceholder('Writing your document...');
  ui.startTimer();
  try {
    const result = await generateDocument(state.transcript);
    state.markdown = result.markdown;
    ui.showDocument(result.html);
    ui.setDocumentActionsEnabled(true);
    ui.setStep(2, 'done');
    ui.setStep(3, 'done');
    ui.setStatus('Done. Your document is ready.');
    ui.showTab('doc');
  } catch (err) {
    ui.setStep(2, 'error');
    ui.showDocumentPlaceholder(
      'The document could not be generated. Your transcript is available in the Transcript tab.');
    ui.setStatus('');
    ui.showError(err.message, makeDocument);
  } finally {
    ui.stopTimer();
    ui.setConvertBusy(false);
  }
}

async function handleSubmit(event) {
  event.preventDefault();
  ui.setConvertBusy(true);
  state.transcript = '';
  state.markdown = '';
  ui.resetUI();
  ui.setStep(1, 'active');
  ui.startTimer();
  try {
    const { transcript } = await transcribe($('url').value.trim());
    state.transcript = transcript;
    ui.setStep(1, 'done');
    ui.stopTimer();
    ui.showTranscript(transcript);
    await makeDocument();
  } catch (err) {
    ui.stopTimer();
    ui.setStep(1, 'error');
    ui.setStatus('');
    ui.showError(err.message);
    ui.setConvertBusy(false);
  }
}

async function handlePdf() {
  ui.setPdfBusy(true);
  try {
    saveBlob(await fetchPdf(state.markdown), 'DolphoAI-document.pdf');
  } catch (err) {
    ui.showError(err.message);
  } finally {
    ui.setPdfBusy(false);
  }
}

function handlePrint() {
  ui.showTab('doc');
  window.print();
}

function init() {
  $('form').addEventListener('submit', handleSubmit);
  $('pdfBtn').addEventListener('click', handlePdf);
  $('printBtn').addEventListener('click', handlePrint);
  $('copyTr').addEventListener('click', () => copyToClipboard(state.transcript, $('copyTr'), 'Copy transcript'));
  $('copyDoc').addEventListener('click', () => copyToClipboard(state.markdown, $('copyDoc'), 'Copy Markdown'));
  $('tabDoc').addEventListener('click', () => ui.showTab('doc'));
  $('tabTr').addEventListener('click', () => ui.showTab('tr'));
}

init();
