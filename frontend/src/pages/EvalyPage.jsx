import { useCallback, useEffect, useState } from 'react';
import EvalyTable from '../components/EvalyTable.jsx';
import JournalPanel from '../components/JournalPanel.jsx';
import { fetchEvaly, fetchJournal, getErrorMessage, saveJournal } from '../api/api.js';

export default function EvalyPage() {
  const [runs, setRuns] = useState([]);
  const [entries, setEntries] = useState([]);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');

  const loadData = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const [evaluationRuns, journalEntries] = await Promise.all([fetchEvaly(), fetchJournal()]);
      setRuns(evaluationRuns);
      setEntries(journalEntries);
    } catch (requestError) {
      setError(getErrorMessage(requestError));
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => { loadData(); }, [loadData]);

  async function addReflection(reflection) {
    setSaving(true);
    setError('');
    try {
      const entry = await saveJournal(reflection);
      setEntries((current) => [entry, ...current]);
      return true;
    } catch (requestError) {
      setError(getErrorMessage(requestError));
      return false;
    } finally {
      setSaving(false);
    }
  }

  function exportReport() {
    const lines = [
      '# GenAI Studio experiment report',
      `Exported: ${new Date().toLocaleString()}`,
      '',
      '## Evaluation runs',
      ...runs.map((run) => [
        `### ${run.task} · ${new Date(run.createdAt).toLocaleString()}`,
        `- Latency: ${run.latencyMs} ms`,
        `- Estimated tokens: ${run.tokenCount}`,
        `- Word overlap: ${run.score == null ? 'not scored' : `${(run.score * 100).toFixed(1)}%`}`,
        `- Prompt: ${run.prompt}`,
        `- Output: ${run.output}`,
        '',
      ].join('\n')),
      '## Journal reflections',
      ...entries.map((entry) => `- ${new Date(entry.createdAt).toLocaleString()}: ${entry.reflection}`),
    ];
    const blob = new Blob([lines.join('\n')], { type: 'text/markdown;charset=utf-8' });
    const url = URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = url;
    link.download = 'genai-studio-report.md';
    link.click();
    URL.revokeObjectURL(url);
  }

  return (
    <div className="page-wrap">
      <div className="page-intro eval-intro">
        <div className="eyebrow">OBSERVE / 03</div>
        <h1>Measure what<br /><span>the model does.</span></h1>
        <p>Review run-by-run latency and reference overlap, then reflect on the outcomes.</p>
        <button className="button button-secondary export-button" onClick={exportReport} disabled={loading || (runs.length === 0 && entries.length === 0)}>
          Export report <span aria-hidden="true">↓</span>
        </button>
      </div>
      {error && <div className="error-banner" role="alert"><strong>Could not load data</strong><span>{error}</span><button onClick={() => setError('')} aria-label="Dismiss error">×</button></div>}
      <div className="evaluation-layout">
        <EvalyTable runs={runs} loading={loading} />
        <JournalPanel entries={entries} onSave={addReflection} loading={saving} />
      </div>
    </div>
  );
}
