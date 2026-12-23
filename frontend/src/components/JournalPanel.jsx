import { useState } from 'react';

export default function JournalPanel({ entries, onSave, loading }) {
  const [reflection, setReflection] = useState('');

  async function submit(event) {
    event.preventDefault();
    if (!reflection.trim() || loading) return;
    const saved = await onSave(reflection.trim());
    if (saved) setReflection('');
  }

  return (
    <section className="panel journal-panel">
      <div className="panel-heading">
        <div><div className="eyebrow">REFLECTION</div><h2>Experiment journal</h2></div>
        <span className="quiet-tag">PERSISTED</span>
      </div>
      <p className="muted-copy">Capture what you learned, what surprised you, or what you would change next time.</p>
      <form onSubmit={submit}>
        <label className="field-label" htmlFor="reflection">Your reflection</label>
        <textarea id="reflection" className="text-input text-area" rows={4} value={reflection} onChange={(event) => setReflection(event.target.value)} maxLength={10000} placeholder="What did this experiment teach you about prompts or model behavior?" />
        <div className="panel-actions">
          <span className="muted-small">{reflection.length} / 10,000 characters</span>
          <button className="button button-primary" disabled={loading || !reflection.trim()}>{loading ? 'Saving…' : 'Save reflection'} <span>↗</span></button>
        </div>
      </form>
      <div className="journal-list">
        {entries.length === 0 ? <p className="empty-copy">Your saved reflections will be listed here.</p> : entries.map((entry) => (
          <article className="journal-entry" key={entry.id}>
            <time>{new Date(entry.createdAt).toLocaleString()}</time>
            <p>{entry.reflection}</p>
          </article>
        ))}
      </div>
    </section>
  );
}
