import React from 'react';
import { BrowserRouter, Routes, Route, Link } from 'react-router-dom';
import SearchPage from './pages/SearchPage';
import ListingDetailPage from './pages/ListingDetailPage';
import './App.css';

function Header() {
  return (
    <header className="app-header">
      <Link to="/" className="logo">
        <span className="logo-icon">⌂</span>
        <span>HomeSearch</span>
      </Link>
      <nav className="nav-links">
        <Link to="/">Search</Link>
        <a href="http://localhost:8080/swagger-ui.html" target="_blank" rel="noreferrer">API Docs</a>
      </nav>
    </header>
  );
}

export default function App() {
  return (
    <BrowserRouter>
      <Header />
      <main className="app-main">
        <Routes>
          <Route path="/" element={<SearchPage />} />
          <Route path="/listing/:id" element={<ListingDetailPage />} />
        </Routes>
      </main>
    </BrowserRouter>
  );
}
