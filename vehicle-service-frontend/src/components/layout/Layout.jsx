import React from "react";
import Sidebar from "./Sidebar";

function Layout({ user, activeMenu, onMenuChange, onLogout, children }) {
  const roleLabel = {
    ADMIN: "Administrator",
    MECHANIC: "Mechanic",
    CUSTOMER: "Customer",
  }[user.role] || user.role;

  return (
    <>
      <header className="app-header">
        <div className="brand">
          <div className="brand-logo">
            <img src="/logo.jpeg" alt="logo" />
          </div>
          <div>
            <div className="brand-name">⚙️ Auto Service</div>
            <div className="brand-sub">Vehicle Service Management System</div>
          </div>
        </div>
        <div className="header-ornament" />
        <div className="user-info">
          <span style={{ fontSize: 13 }}>{user.fullName}</span>
          <span className="user-role-badge">{roleLabel}</span>
          <button onClick={onLogout} className="btn btn-sm"
            style={{ background: "rgba(255,255,255,0.1)", color: "white", border: "1px solid rgba(255,255,255,0.25)" }}>
            Logout
          </button>
        </div>
      </header>
      <div className="app-layout">
        <Sidebar role={user.role} activeMenu={activeMenu} onMenuChange={onMenuChange} />
        <main className="main-content">{children}</main>
      </div>
    </>
  );
}

export default Layout;
