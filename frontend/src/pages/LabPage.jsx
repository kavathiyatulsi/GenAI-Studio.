import { useState } from 'react';
import PromptLab from '../components/PromptLab.jsx';
import { getErrorMessage, runLab } from '../api/api.js';

export default function LabPage() {
  const [results, setResults] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  async function runExperiment(request) {
    setLoading(true);
    setError('');
    setResults([]);
    try {
      setResults(await runLab(request));
    } catch (requestError) {
      setError(getErrorMessage(requestError));
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="page-wrap">
      {error && <div className="error-banner" role="alert"><strong>Experiment failed</strong><span>{error}</span><button onClick={() => setError('')} aria-label="Dismiss error">×</button></div>}
      <PromptLab onRun={runExperiment} results={results} loading={loading} />
    </div>
  );
}
