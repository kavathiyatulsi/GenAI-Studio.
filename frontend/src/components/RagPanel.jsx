import { useState } from 'react';
import { getErrorMessage, ragAsk } from '../api/api.js';

export default function RagPanel({ documentId, onError }) {
  const [question, setQuestion] = useState('');
  const [result, setResult] = useState(null);
  const [loading, setLoading] = useState(false);

  async function submit(event) {
    event.preventDefault();
    if (!documentId || !question.trim() || loading) return;
    setLoading(true);
    try {
      setResult(await ragAsk(documentId, question.trim()));
    } catch (error) {
      onError(getErrorMessage(error));
    } finally {
      setLoading(false);
    }
  }

  return (
    <section className="panel rag-panel">
      <div className="panel-heading">
        <div>
          <div className="eyebrow">04 / RETRIEVAL-AUGMENTED</div>
          <h2>Evidence-first RAG</h2>
        </div>
        {result && <span className={`confidence-tag ${result.grounded ? 'grounded' : 'ungrounded'}`}>{result.grounded ? 'GROUNDED' : 'NO EVIDENCE'}</span>}
      </div>
      <p className="muted-copy">Keyword overlap retrieves up to four text chunks. The model is instructed to answer only from those passages.</p>
      <form className="chat-form rag-form" onSubmit={submit}>
        <input
          className="text-input"
          value={question}
          onChange={(event) => setQuestion(event.target.value)}
          placeholder="Ask a question that needs evidence…"
          disabled={!documentId || loading}
          maxLength={4000}
          aria-label="Question for evidence retrieval"
        />
        <button className="button button-secondary" disabled={!documentId || !question.trim() || loading}>
          {loading ? 'Retrieving…' : 'Retrieve & answer'}
        </button>
      </form>
      {result && (
        <div className="rag-result">
          <div className="body-copy answer-copy">{result.answer}</div>
          <div className="responsible-note">
            <strong>RESPONSIBLE AI · {result.confidence}</strong>
            <span>{result.grounded ? `${result.usedChunks.length} evidence chunk(s) shown below.` : 'No answer was generated without supporting evidence.'}</span>
          </div>
          {result.usedChunks?.map((chunk) => (
            <details className="evidence-card" key={chunk.position}>
              <summary>Chunk {chunk.position} <span>{chunk.overlapScore} matching terms</span></summary>
              <p>{chunk.text}</p>
            </details>
          ))}
        </div>
      )}
    </section>
  );
}
