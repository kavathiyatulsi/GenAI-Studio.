import { useState } from 'react';
import StudyPage from './pages/StudyPage.jsx';
import LabPage from './pages/LabPage.jsx';
import EvalyPage from './pages/EvalyPage.jsx';

const tabs = [
  { id: 'study', label: 'Study studio', number: '01' },
  { id: 'lab', label: 'Prompt lab', number: '02' },
  { id: 'eval', label: 'Evaluation', number: '03' },
];

export default function App() {
  const [active, setActive] = useState('study');

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <a className="brand" href="#" onClick={() => setActive('study')}>
          <span className="brand-mark">G</span>
          <span>GenAI<span className="brand-light"> Studio</span></span>
        </a>
        <div className="nav-caption">WORKSPACE</div>
        <nav className="side-nav" aria-label="Main navigation">
          {tabs.map((tab) => (
            <button
              className={`nav-item ${active === tab.id ? 'active' : ''}`}
              key={tab.id}
              onClick={() => setActive(tab.id)}
            >
              <span className="nav-number">{tab.number}</span>
              <span>{tab.label}</span>
              {active === tab.id && <span className="nav-indicator" />}
            </button>
          ))}
        </nav>
        <div className="sidebar-bottom">
          <div className="sidebar-status"><span className="status-dot" /> Local-first workspace</div>
          <p>Learn by asking better questions.</p>
        </div>
      </aside>

      <main className="main-content">
        <header className="topbar">
          <div className="breadcrumbs">WORKSPACE <span>/</span> {tabs.find((tab) => tab.id === active)?.label.toUpperCase()}</div>
          <div className="provider-badge"><span className="status-dot" /> LOCAL-FIRST · SERVER CONFIGURED</div>
        </header>
        {active === 'study' && <StudyPage />}
        {active === 'lab' && <LabPage />}
        {active === 'eval' && <EvalyPage />}
        <footer className="footer-note">GENAI STUDIO <span>·</span> HONORS LEARNING WORKBENCH</footer>
      </main>
    </div>
  );
}
