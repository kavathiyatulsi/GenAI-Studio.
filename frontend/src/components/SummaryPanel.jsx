export default function SummaryPanel({ summary, onSummarize, loading, disabled }) {
  return (
    <section className="panel">
      <div className="panel-heading">
        <div>
          <div className="eyebrow">02 / SYNTHESIS</div>
          <h2>Summary studio</h2>
        </div>
        <button className="button button-secondary" onClick={onSummarize} disabled={disabled || loading}>
          {loading ? 'Thinking…' : 'Generate summary'}
        </button>
      </div>
      {summary ? (
        <div className="summary-content">
          <p className="body-copy">{summary.summary}</p>
          {summary.keyPoints?.length > 0 && (
            <div className="key-points">
              <div className="field-label">KEY TAKEAWAYS</div>
              <ol>{summary.keyPoints.map((point, index) => <li key={`${index}-${point}`}>{point}</li>)}</ol>
            </div>
          )}
        </div>
      ) : <p className="empty-copy">A concise study note and five key points will appear here.</p>}
    </section>
  );
}
