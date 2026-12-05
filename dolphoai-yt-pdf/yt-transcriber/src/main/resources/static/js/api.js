// All communication with the Spring Boot backend lives here

async function errorMessage(res) {
  try {
    const data = await res.json();
    if (data && data.error) return data.error;
  } catch (e) { /* response was not JSON */ }
  return 'Request failed (' + res.status + ')';
}

async function post(path, body) {
  const res = await fetch(path, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(body)
  });
  if (!res.ok) throw new Error(await errorMessage(res));
  return res;
}

/** YouTube URL -> { transcript } */
export async function transcribe(url) {
  return (await post('/api/transcribe', { url })).json();
}

/** Transcript -> { markdown, html } */
export async function generateDocument(text) {
  return (await post('/api/document', { text })).json();
}

/** Markdown -> PDF Blob */
export async function fetchPdf(markdown) {
  return (await post('/api/pdf', { text: markdown })).blob();
}
