import { useState } from 'react';

const initialVariants = [
  'Explain the idea to a beginner using a simple analogy.',
  'Give a precise, step-by-step explanation with key terms.',
  'Challenge the idea: identify assumptions, limitations, and an example.',
];

export default function PromptLab({ onRun, results, loading }) {
  const [basePrompt, setBasePrompt] = useState('Explain why attention is useful in sequence models.');
  const [variants, setVariants] = useState(initialVariants);
  const [role, setRole] = useState('A patient AI tutor');
  const [tone, setTone] = useState('clear and thoughtful');
  const [temperature, setTemperature] = useState(0.7);
  const [maxTokens, setMaxTokens] = useState(512);
  const [reference, setReference] = useState('');

  function updateVariant(index, value) {
    setVariants((current) => current.map((variant, itemIndex) => itemIndex === index ? value : variant));
  }

  function submit(event) {
    event.preventDefault();
    const included = variants.filter((variant) => variant.trim());
    if (!basePrompt.trim() || included.length === 0) return;
    onRun({
      basePrompt,
      variants: included,
      role,
      tone,
      temperature: Number(temperature),
      maxTokens: Number(maxTokens),
      reference: reference.trim() || null,
    });
  }

  return (
    <div className="page-wrap">
      <div className="page-intro">
        <div className="eyebrow">EXPERIMENT / 02</div>
        <h1>Small prompt changes.<br /><span>Different answers.</span></h1>
        <p>Run up to three instructions against the same task and compare what changes.</p>
      </div>
      <form className="panel lab-form" onSubmit={submit}>
        <div className="panel-heading">
          <div><div className="eyebrow">SHARED TASK</div><h2>Set the experiment</h2></div>
          <span className="quiet-tag">PARALLEL RUNS</span>
        </div>
        <label className="field-label" htmlFor="lab-prompt">Base prompt</label>
        <textarea id="lab-prompt" className="text-input text-area" rows={3} value={basePrompt} onChange={(event) => setBasePrompt(event.target.value)} maxLength={8000} />
        <div className="settings-grid">
          <div><label className="field-label" htmlFor="lab-role">System role</label><input id="lab-role" className="text-input" value={role} onChange={(event) => setRole(event.target.value)} maxLength={500} /></div>
          <div><label className="field-label" htmlFor="lab-tone">Tone</label><input id="lab-tone" className="text-input" value={tone} onChange={(event) => setTone(event.target.value)} maxLength={500} /></div>
          <div>
            <label className="field-label" htmlFor="lab-temp">Temperature <span className="range-value">{Number(temperature).toFixed(1)}</span></label>
            <input id="lab-temp" className="range-input" type="range" min="0" max="2" step="0.1" value={temperature} onChange={(event) => setTemperature(event.target.value)} />
          </div>
          <div>
            <label className="field-label" htmlFor="lab-max-tokens">Maximum output</label>
            <input id="lab-max-tokens" className="text-input" type="number" min="32" max="4096" step="32" value={maxTokens} onChange={(event) => setMaxTokens(event.target.value === '' ? '' : Number(event.target.value))} />
          </div>
        </div>
        <div className="variant-edit-grid">
          {variants.map((variant, index) => (
            <div key={index}>
              <label className="field-label" htmlFor={`variant-${index}`}>VARIANT 0{index + 1}</label>
              <textarea id={`variant-${index}`} className="text-input text-area variant-input" rows={3} value={variant} onChange={(event) => updateVariant(index, event.target.value)} maxLength={4000} />
            </div>
          ))}
        </div>
        <label className="field-label" htmlFor="reference">Reference answer <span className="optional-label">OPTIONAL · FOR OVERLAP SCORING</span></label>
        <textarea id="reference" className="text-input text-area" rows={2} value={reference} onChange={(event) => setReference(event.target.value)} maxLength={12000} placeholder="Add a reference to calculate word overlap." />
        <div className="panel-actions">
          <span className="muted-small">Each variant becomes a separate evaluation run.</span>
          <button className="button button-primary" disabled={loading || !basePrompt.trim() || !variants.some((variant) => variant.trim()) || maxTokens < 32 || maxTokens > 4096}>
            {loading ? 'Running experiments…' : 'Run comparison'} <span>↗</span>
          </button>
        </div>
      </form>

      {results?.length > 0 && (
        <section className="results-section">
          <div className="section-title"><div className="eyebrow">RESULTS</div><h2>Compare outputs</h2></div>
          <div className="variant-results">
            {results.map((result, index) => (
              <article className="panel result-card" key={result.evaluationId ?? index}>
                <div className="result-number">0{index + 1}</div>
                <h3>{result.variant}</h3>
                <p className="body-copy result-output">{result.output}</p>
                <div className="result-metrics">
                  <span>{result.latencyMs} ms</span>
                  <span>{result.tokenCount} est. tokens</span>
                  <span>{result.score == null ? 'No reference' : `Overlap ${(result.score * 100).toFixed(1)}%`}</span>
                </div>
              </article>
            ))}
          </div>
        </section>
      )}
    </div>
  );
}
