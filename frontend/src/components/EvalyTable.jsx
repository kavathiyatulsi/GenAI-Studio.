function formatScore(score) {
  return score == null ? '—' : `${(score * 100).toFixed(1)}%`;
}

export default function EvalyTable({ runs, loading }) {
  return (
    <section className="panel table-panel">
      <div className="panel-heading">
        <div><div className="eyebrow">MEASUREMENT</div><h2>Evaluation runs</h2></div>
        <span className="quiet-tag">{runs.length} TOTAL</span>
      </div>
      {loading ? <p className="empty-copy">Loading evaluation history…</p> : runs.length === 0 ? (
        <p className="empty-copy">No runs yet. Generate text or try the Prompt Lab to start your experiment history.</p>
      ) : (
        <div className="table-scroll">
          <table>
            <thead><tr><th>TASK</th><th>PROMPT</th><th>OUTPUT / SETTINGS</th><th>WORD OVERLAP</th><th>LATENCY</th><th>EST. TOKENS</th><th>CREATED</th></tr></thead>
            <tbody>
              {runs.map((run) => (
                <tr key={run.id}>
                  <td><span className="task-pill">{run.task}</span></td>
                  <td className="prompt-cell" title={run.prompt}>{run.prompt}</td>
                  <td>
                    <details className="run-inspector">
                      <summary>Inspect</summary>
                      <div><strong>Output</strong><p>{run.output}</p><strong>Settings</strong><pre>{run.settings}</pre></div>
                    </details>
                  </td>
                  <td>{formatScore(run.score)}</td>
                  <td>{run.latencyMs} ms</td>
                  <td>{run.tokenCount}</td>
                  <td>{new Date(run.createdAt).toLocaleString()}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
      <p className="table-footnote">Word overlap is reference-word recall, not a semantic quality score. Token counts are estimates.</p>
    </section>
  );
}
