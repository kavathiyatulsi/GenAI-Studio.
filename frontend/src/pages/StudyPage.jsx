import { useState } from 'react';
import PasteText from '../components/PasteText.jsx';
import SummaryPanel from '../components/SummaryPanel.jsx';
import ChatBox from '../components/ChatBox.jsx';
import RagPanel from '../components/RagPanel.jsx';
import { generateText, getErrorMessage, summarize, uploadDocument } from '../api/api.js';

export default function StudyPage() {
  const [title, setTitle] = useState('');
  const [content, setContent] = useState('');
  const [document, setDocument] = useState(null);
  const [summary, setSummary] = useState(null);
  const [uploading, setUploading] = useState(false);
  const [summarizing, setSummarizing] = useState(false);
  const [generating, setGenerating] = useState(false);
  const [error, setError] = useState('');
  const [prompt, setPrompt] = useState('Explain the difference between training data and inference.');
  const [role, setRole] = useState('A helpful study assistant');
  const [tone, setTone] = useState('plain language');
  const [temperature, setTemperature] = useState(0.7);
  const [maxTokens, setMaxTokens] = useState(512);
  const [reference, setReference] = useState('');
  const [generated, setGenerated] = useState(null);

  function updateSource(field, value) {
    if (field === 'title') setTitle(value);
    if (field === 'content') setContent(value);
  }

  async function saveDocument() {
    setUploading(true);
    setError('');
    try {
      const saved = await uploadDocument(title.trim(), content.trim());
      setDocument(saved);
      setSummary(null);
    } catch (requestError) {
      setError(getErrorMessage(requestError));
    } finally {
      setUploading(false);
    }
  }

  async function createSummary() {
    if (!document) return;
    setSummarizing(true);
    setError('');
    try {
      setSummary(await summarize(document.id));
    } catch (requestError) {
      setError(getErrorMessage(requestError));
    } finally {
      setSummarizing(false);
    }
  }

  async function createText(event) {
    event.preventDefault();
    if (!prompt.trim()) return;
    setGenerating(true);
    setError('');
    try {
      setGenerated(await generateText({
        prompt,
        role,
        tone,
        temperature: Number(temperature),
        maxTokens: Number(maxTokens),
        reference: reference.trim() || null,
      }));
    } catch (requestError) {
      setError(getErrorMessage(requestError));
    } finally {
      setGenerating(false);
    }
  }

  return (
    <div className="page-wrap">
      <div className="page-intro">
        <div className="eyebrow">LEARN / 01</div>
        <h1>Make ideas<br /><span>make sense.</span></h1>
        <p>Generate, summarize, and question material with a model you can inspect.</p>
      </div>
      {error && <div className="error-banner" role="alert"><strong>Request failed</strong><span>{error}</span><button onClick={() => setError('')} aria-label="Dismiss error">×</button></div>}

      <div className="study-grid">
        <div className="study-column">
          <PasteText
            title={title}
            value={content}
            onChange={updateSource}
            onUpload={saveDocument}
            loading={uploading}
            document={document}
          />
          <SummaryPanel summary={summary} onSummarize={createSummary} loading={summarizing} disabled={!document} />
        </div>
        <div className="study-column">
          <section className="panel generation-panel">
            <div className="panel-heading">
              <div><div className="eyebrow">TEXT GENERATION</div><h2>Shape the response</h2></div>
              <span className="quiet-tag">PROMPT → OUTPUT</span>
            </div>
            <form onSubmit={createText}>
              <label className="field-label" htmlFor="text-prompt">Your prompt</label>
              <textarea id="text-prompt" className="text-input text-area" rows={4} value={prompt} onChange={(event) => setPrompt(event.target.value)} maxLength={8000} />
              <div className="settings-grid">
                <div><label className="field-label" htmlFor="text-role">System role</label><input id="text-role" className="text-input" value={role} onChange={(event) => setRole(event.target.value)} maxLength={500} /></div>
                <div><label className="field-label" htmlFor="text-tone">Tone</label><input id="text-tone" className="text-input" value={tone} onChange={(event) => setTone(event.target.value)} maxLength={500} /></div>
                <div><label className="field-label" htmlFor="text-max-tokens">Maximum output</label><input id="text-max-tokens" className="text-input" type="number" min="32" max="4096" step="32" value={maxTokens} onChange={(event) => setMaxTokens(event.target.value === '' ? '' : Number(event.target.value))} /></div>
              </div>
              <div className="temperature-row">
                <label className="field-label" htmlFor="text-temperature">Temperature <span className="range-value">{Number(temperature).toFixed(1)}</span></label>
                <input id="text-temperature" className="range-input" type="range" min="0" max="2" step="0.1" value={temperature} onChange={(event) => setTemperature(event.target.value)} />
              </div>
              <label className="field-label" htmlFor="text-reference">Reference answer <span className="optional-label">OPTIONAL · EVALUATION</span></label>
              <textarea id="text-reference" className="text-input text-area" rows={2} value={reference} onChange={(event) => setReference(event.target.value)} maxLength={12000} placeholder="Enter a reference to calculate overlap." />
              <div className="panel-actions">
                <span className="muted-small">Maximum output: {maxTokens || 0} tokens</span>
                <button className="button button-primary" disabled={generating || !prompt.trim() || maxTokens < 32 || maxTokens > 4096}>{generating ? 'Generating…' : 'Generate text'} <span>↗</span></button>
              </div>
            </form>
            {generated && (
              <div className="generated-output">
                <div className="eyebrow">GENERATED OUTPUT</div>
                <p className="body-copy">{generated.output}</p>
                <div className="result-metrics">
                  <span>{generated.latencyMs} ms</span><span>{generated.tokenCount} est. tokens</span>
                  <span>{generated.score == null ? 'No reference' : `Overlap ${(generated.score * 100).toFixed(1)}%`}</span>
                </div>
              </div>
            )}
          </section>
          <ChatBox documentId={document?.id} onError={setError} />
        </div>
      </div>
      <RagPanel documentId={document?.id} onError={setError} />
    </div>
  );
}
