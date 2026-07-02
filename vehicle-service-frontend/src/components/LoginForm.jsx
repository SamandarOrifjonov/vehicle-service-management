import React, { useState } from "react";
import api from "../api/api";
import "../styles.css";

function LoginForm({ onLogin }) {
  const [mode, setMode] = useState("login");
  const [fullName, setFullName] = useState("");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);
  const [showPassword, setShowPassword] = useState(false);

  const handleSubmit = async e => {
    e.preventDefault();
    setError("");
    setLoading(true);
    try {
      if (mode === "login") {
        const res = await api.post("/auth/login", { email, password });
        onLogin(res.data);
      } else {
        const res = await api.post("/auth/register", { fullName, email, password });
        onLogin(res.data);
      }
    } catch (err) {
      const msg = err.response?.data?.message;
      setError(msg || (mode === "login" ? "Invalid email or password" : "Registration failed"));
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="login-page">
      {/* Left side — branding */}
      <div className="login-left">
        <div className="ornament-line" />
        <h1>🚗 Auto Service</h1>
        <p>
          A modern system for managing vehicle service operations.
          Handle orders, mechanics, and invoices in one place.
        </p>
        <div className="login-badges">
          <div className="badge">Online booking for customers</div>
          <div className="badge">Dashboard for managers and mechanics</div>
          <div className="badge">Order history and reports</div>
          <div className="badge">Automated invoicing</div>
        </div>
      </div>

      {/* Right side — form */}
      <div className="login-right">
        <div className="login-container">
          <div className="login-logo-area">
            <div className="logo-circle">⚙️</div>
            <div className="login-title">
              <h2>{mode === "login" ? "Sign In" : "Register"}</h2>
              <p>{mode === "login" ? "Sign in to your account" : "Create a new customer account"}</p>
            </div>
          </div>

          <form onSubmit={handleSubmit}>
            {mode === "register" && (
              <div className="form-group">
                <label>Full Name</label>
                <input className="form-control" placeholder="John Smith"
                  value={fullName} onChange={e => setFullName(e.target.value)} required />
              </div>
            )}
            <div className="form-group">
              <label>Email</label>
              <input type="email" className="form-control" placeholder="john@example.com"
                value={email} onChange={e => setEmail(e.target.value)} required />
            </div>
            <div className="form-group">
              <label>Password</label>
              <div style={{ position: "relative" }}>
                <input
                  type={showPassword ? "text" : "password"}
                  className="form-control"
                  placeholder="Enter your password"
                  value={password}
                  onChange={e => setPassword(e.target.value)}
                  style={{ paddingRight: 48 }}
                  required
                />
                <button
                  type="button"
                  onClick={() => setShowPassword(p => !p)}
                  style={{
                    position:"absolute", right:10, top:"50%",
                    transform:"translateY(-50%)", background:"none",
                    border:"none", cursor:"pointer", padding:4,
                    color:"var(--text-muted)", display:"flex",
                    alignItems:"center"
                  }}
                  title={showPassword ? "Hide password" : "Show password"}
                >
                  {showPassword ? (
                    <svg width="20" height="20" viewBox="0 0 24 24" fill="none"
                      stroke="currentColor" strokeWidth="2"
                      strokeLinecap="round" strokeLinejoin="round">
                      <path d="M17.94 17.94A10.07 10.07 0 0112 20c-7 0-11-8-11-8a18.45 18.45 0 015.06-5.94"/>
                      <path d="M9.9 4.24A9.12 9.12 0 0112 4c7 0 11 8 11 8a18.5 18.5 0 01-2.16 3.19"/>
                      <line x1="1" y1="1" x2="23" y2="23"/>
                    </svg>
                  ) : (
                    <svg width="20" height="20" viewBox="0 0 24 24" fill="none"
                      stroke="currentColor" strokeWidth="2"
                      strokeLinecap="round" strokeLinejoin="round">
                      <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/>
                      <circle cx="12" cy="12" r="3"/>
                    </svg>
                  )}
                </button>
              </div>
            </div>

            {error && <div className="error-text">{error}</div>}

            <button type="submit" className="btn btn-primary"
              style={{ width: "100%", marginTop: 8, justifyContent: "center", padding: "12px", fontSize: 14 }}
              disabled={loading}>
              {loading ? "⏳ Loading..." : mode === "login" ? "Sign In →" : "Register →"}
            </button>
          </form>

          <div style={{ marginTop: 14, textAlign: "center" }}>
            <span className="label-muted">
              {mode === "login" ? "Don't have an account? " : "Already have an account? "}
              <button type="button" className="btn-link"
                onClick={() => { setMode(mode === "login" ? "register" : "login"); setError(""); }}>
                {mode === "login" ? "Register" : "Sign In"}
              </button>
            </span>
          </div>

          {mode === "login" && (
            <div style={{ marginTop: 16, padding: "12px 14px", background: "var(--cream)", borderRadius: 8, border: "1px solid var(--border)" }}>
              <div style={{ fontSize: 11, fontWeight: 700, color: "var(--text-muted)", textTransform: "uppercase", letterSpacing: "0.05em", marginBottom: 6 }}>
                Test Credentials
              </div>
              <div style={{ fontSize: 12, color: "var(--text-soft)", lineHeight: 1.8 }}>
                <span style={{ color: "var(--primary)", fontWeight: 600 }}>Admin:</span> admin@vehicle.uz / admin123<br />
                <span style={{ color: "var(--gold)", fontWeight: 600 }}>Mechanic:</span> moy@vehicle.uz / mechanic123
              </div>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}

export default LoginForm;
