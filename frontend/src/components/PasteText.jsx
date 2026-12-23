export default function PasteText({ title, value, onChange, onUpload, loading, document }) {
  return (
    <section className="panel document-panel">
      <div className="panel-heading">
        <div>
          <div className="eyebrow">01 / SOURCE MATERIAL</div>
          <h2>Bring your context</h2>
        </div>
        {document && <span className="saved-badge">SAVED · #{document.id}</span>}
      </div>
      <label className="field-label" htmlFor="document-title">Document title</label>
      <input
        id="document-title"
        className="text-input"
        value={title}
        onChange={(event) => onChange('title', event.target.value)}
        placeholder="e.g. Neural networks — lecture notes"
        maxLength={200}
      />
      <label className="field-label" htmlFor="document-content">Paste study material</label>
      <textarea
        id="document-content"
        className="text-input text-area source-area"
        value={value}
        onChange={(event) => onChange('content', event.target.value)}
        placeholder="Paste an article, lecture notes, or any material you want to explore…"
        maxLength={200000}
        rows={9}
      />
      <div className="panel-actions">
        <span className="muted-small">{value.length.toLocaleString()} / 200,000 characters</span>
        <button className="button button-primary" onClick={onUpload} disabled={loading || !title.trim() || !value.trim()}>
          {loading ? 'Saving…' : document ? 'Update document' : 'Save document'} <span aria-hidden="true">↗</span>
        </button>
      </div>
    </section>
  );
}
