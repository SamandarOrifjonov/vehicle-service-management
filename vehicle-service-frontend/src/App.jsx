import React, { useState } from "react";
import LoginForm from "./components/LoginForm";
import Layout from "./components/layout/Layout";
import CustomerDashboard from "./components/CustomerDashboard";
import AdminDashboard from "./components/ManagerDashboard";
import MechanicDashboard from "./components/MechanicDashboard";
import "./styles.css";

function App() {
  const [user, setUser] = useState(() => {
    const saved = localStorage.getItem("user");
    return saved ? JSON.parse(saved) : null;
  });
  const [activeMenu, setActiveMenu] = useState("orders");

  const handleLogin = u => {
    localStorage.setItem("token", u.token);
    localStorage.setItem("user", JSON.stringify(u));
    setUser(u);
    if (u.role === "CUSTOMER") setActiveMenu("dashboard");
    else setActiveMenu("orders");
  };

  const handleLogout = () => {
    localStorage.removeItem("token");
    localStorage.removeItem("user");
    setUser(null);
  };

  if (!user) return <LoginForm onLogin={handleLogin} />;

  let content = null;
  if (user.role === "CUSTOMER") {
    content = <CustomerDashboard user={user} activeMenu={activeMenu} />;
  } else if (user.role === "ADMIN") {
    content = <AdminDashboard user={user} activeMenu={activeMenu} />;
  } else if (user.role === "MECHANIC") {
    content = <MechanicDashboard user={user} activeMenu={activeMenu} />;
  }

  return (
    <Layout user={user} activeMenu={activeMenu} onMenuChange={setActiveMenu} onLogout={handleLogout}>
      {content}
    </Layout>
  );
}

export default App;
