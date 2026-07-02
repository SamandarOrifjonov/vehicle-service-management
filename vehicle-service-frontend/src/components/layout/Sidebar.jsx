import React from "react";

function Sidebar({ role, activeMenu, onMenuChange }) {
  const items = [];

  if (role === "CUSTOMER") {
    items.push({ key: "dashboard", label: "My Orders", icon: "📋" });
    items.push({ key: "vehicles",  label: "My Vehicles", icon: "🚗" });
  }

  if (role === "ADMIN") {
    items.push({ key: "orders",       label: "Orders",         icon: "📋" });
    items.push({ key: "dashboard",    label: "Dashboard",      icon: "📊" });
    items.push({ key: "serviceTypes", label: "Service Types",  icon: "🛠️" });
    items.push({ key: "users",        label: "Mechanics",      icon: "👷" });
    items.push({ key: "staff",        label: "Add Staff",      icon: "➕" });
  }

  if (role === "MECHANIC") {
    items.push({ key: "orders", label: "My Orders",    icon: "🧾" });
    items.push({ key: "parts",  label: "Spare Parts",  icon: "🔧" });
  }

  return (
    <aside className="sidebar">
      <div className="sidebar-header">
        <div className="sidebar-header-title">Navigation</div>
      </div>
      {items.map(item => (
        <div key={item.key}
          className={"sidebar-item" + (activeMenu === item.key ? " active" : "")}
          onClick={() => onMenuChange(item.key)}>
          <span className="icon">{item.icon}</span>
          <span>{item.label}</span>
        </div>
      ))}
      <div className="sidebar-divider" />
      <div style={{ padding: "8px", textAlign: "center" }}>
        <div style={{ fontSize: 18, marginBottom: 4 }}>🚗</div>
        <div className="label-muted" style={{ fontSize: 11 }}>Vehicle Service System</div>
      </div>
    </aside>
  );
}

export default Sidebar;
