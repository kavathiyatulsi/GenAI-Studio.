import { useEffect, useState } from 'react';
import { ask, fetchChat, getErrorMessage } from '../api/api.js';

export default function ChatBox({ documentId, onError }) {
  const [question, setQuestion] = useState('');
  const [messages, setMessages] = useState([]);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    if (!documentId) {
      setMessages([]);
      return;
    }
    fetchChat(documentId).then(setMessages).catch((error) => onError(getErrorMessage(error)));
  }, [documentId, onError]);

  async function submit(event) {
    event.preventDefault();
    if (!question.trim() || !documentId || loading) return;
    const submitted = question.trim();
    setQuestion('');
    setLoading(true);
    try {
      const response = await ask(documentId, submitted);
      setMessages((existing) => [
        ...existing,
        { role: 'user', content: submitted },
        { role: 'assistant', content: response.answer },
      ]);
    } catch (error) {
      onError(getErrorMessage(error));
      setQuestion(submitted);
    } finally {
      setLoading(false);
    }
  }

  return (
    <section className="panel chat-panel">
      <div className="panel-heading">
        <div>
          <div className="eyebrow">03 / ASK YOUR DOC</div>
          <h2>Context-aware Q&amp;A</h2>
        </div>
        <span className="quiet-tag">FULL DOCUMENT CONTEXT</span>
      </div>
      <div className="chat-log" aria-live="polite">
        {messages.length === 0 && <p className="empty-copy">Ask a question. Answers are instructed to stay within your document.</p>}
        {messages.map((message, index) => (
          <div className={`chat-message ${message.role}`} key={`${message.role}-${index}`}>
            <span className="chat-role">{message.role === 'user' ? 'YOU' : 'STUDIO'}</span>
            <p>{message.content}</p>
          </div>
        ))}
        {loading && <div className="chat-message assistant"><span className="chat-role">STUDIO</span><p className="loading-dots">Generating answer…</p></div>}
      </div>
      <form className="chat-form" onSubmit={submit}>
        <input
          className="text-input"
          value={question}
          onChange={(event) => setQuestion(event.target.value)}
          placeholder={documentId ? 'Ask something about this material…' : 'Save a document to start asking'}
          disabled={!documentId || loading}
          maxLength={4000}
          aria-label="Question about document"
        />
        <button className="button button-primary" disabled={!documentId || !question.trim() || loading}>Ask <span>↗</span></button>
      </form>
    </section>
  );
}
