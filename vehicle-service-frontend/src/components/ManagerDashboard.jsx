import React, { useEffect, useState } from "react";
import api from "../api/api";

const formatPrice = n => n ? Number(n).toLocaleString("en-US") + " UZS" : "—";
const statusLabel = { PENDING:"Pending", APPROVED:"Approved", IN_PROGRESS:"In Progress", COMPLETED:"Completed", CANCELLED:"Cancelled" };

function ManagerDashboard({ user, activeMenu }) {
  const [orders, setOrders] = useState([]);
  const [serviceTypes, setServiceTypes] = useState([]);
  const [mechanics, setMechanics] = useState([]);
  const [allUsers, setAllUsers] = useState([]);
  const [dashStats, setDashStats] = useState(null);
  const [loading, setLoading] = useState(true);
  const [info, setInfo] = useState("");
  const [error, setError] = useState("");

  const [newServiceType, setNewServiceType] = useState({ name:"", description:"", basePrice:"", defaultMechanicId:"" });
  const [staffForm, setStaffForm] = useState({ fullName:"", email:"", password:"", role:"MECHANIC" });
  const [showStaffPass, setShowStaffPass] = useState(false);

  const showInfo = msg => { setInfo(msg); setTimeout(() => setInfo(""), 5000); };
  const showError = msg => { setError(msg); setTimeout(() => setError(""), 5000); };
  const backendMsg = (e, fallback) => e.response?.data?.message || fallback;

  const loadAll = async () => {
    setLoading(true);
    try {
      const [ord, types, mechs, dash] = await Promise.all([
        api.get("/orders"),
        api.get("/service-types"),
        api.get("/users/mechanics"),
        api.get("/dashboard"),
      ]);
      setOrders(ord.data);
      setServiceTypes(types.data);
      setMechanics(mechs.data);
      setDashStats(dash.data);
      if (user.role === "ADMIN") {
        const users = await api.get("/users");
        setAllUsers(users.data);
      }
    } catch (e) { console.error(e); }
    finally { setLoading(false); }
  };

  useEffect(() => { loadAll(); }, []); // eslint-disable-line

  const changeStatus = async (orderId, status) => {
    try {
      await api.put(`/orders/${orderId}/status`, null, { params: { status } });
      showInfo(`Order #${orderId} status updated to ${statusLabel[status]}`);
      const res = await api.get("/orders");
      setOrders(res.data);
      const dash = await api.get("/dashboard");
      setDashStats(dash.data);
    } catch (e) {
      showError(backendMsg(e, "Failed to update status"));
    }
  };

  const assignMechanic = async (orderId, mechanicId) => {
    try {
      await api.post(`/orders/${orderId}/assign`, { mechanicId });
      showInfo(`Mechanic assigned to order #${orderId}`);
      const res = await api.get("/orders");
      setOrders(res.data);
    } catch (e) {
      showError(backendMsg(e, "Failed to assign mechanic"));
    }
  };

  const generateInvoice = async orderId => {
    try {
      const res = await api.post(`/orders/${orderId}/invoice`);
      showInfo(`Invoice created: ${res.data.invoiceNumber} — ${formatPrice(res.data.amount)}`);
    } catch (e) {
      showError(backendMsg(e, "Failed to generate invoice"));
    }
  };

  const submitServiceType = async e => {
    e.preventDefault();
    try {
      await api.post("/service-types", {
        name: newServiceType.name,
        description: newServiceType.description,
        basePrice: Number(newServiceType.basePrice),
        defaultMechanicId: newServiceType.defaultMechanicId ? Number(newServiceType.defaultMechanicId) : null,
      });
      showInfo("New service type added");
      setNewServiceType({ name:"", description:"", basePrice:"", defaultMechanicId:"" });
      const res = await api.get("/service-types");
      setServiceTypes(res.data);
    } catch (e) {
      showError(backendMsg(e, "Failed to add service type"));
    }
  };

  const submitStaff = async e => {
    e.preventDefault();
    try {
      await api.post("/users/staff", staffForm);
      showInfo(`New staff added: ${staffForm.fullName} (${staffForm.role})`);
      setStaffForm({ fullName:"", email:"", password:"", role:"MECHANIC" });
      const [mechs, users] = await Promise.all([api.get("/users/mechanics"), api.get("/users")]);
      setMechanics(mechs.data);
      setAllUsers(users.data);
    } catch (e) {
      showError(backendMsg(e, "Failed to add staff"));
    }
  };

  if (loading) return <div className="loading-box"><div className="spinner"/><span>Loading...</span></div>;

  const renderDashboard = () => {
    if (!dashStats) return <div className="loading-box"><div className="spinner"/></div>;
    const byStatus = dashStats.ordersByStatus || {};
    const maxVal = Math.max(...Object.values(byStatus), 1);
    const barColors = { PENDING:"#d97706", APPROVED:"#2563eb", IN_PROGRESS:"#0369a1", COMPLETED:"#059669", CANCELLED:"#dc2626" };

    return (
      <>
        <div className="section">
          <div className="card welcome-card">
            <h3>Admin Dashboard 📊</h3>
            <p>System overview — orders, revenue, and statistics.</p>
          </div>
        </div>

        <div className="section">
          <div className="stats-grid">
            <div className="card stat-card"><div className="stat-title">Total Orders</div><div className="stat-value">{dashStats.totalOrders}</div></div>
            <div className="card stat-card green"><div className="stat-title">Total Revenue</div><div className="stat-value" style={{fontSize:18}}>{formatPrice(dashStats.totalRevenue)}</div></div>
            <div className="card stat-card purple"><div className="stat-title">Customers</div><div className="stat-value">{dashStats.totalCustomers}</div></div>
            <div className="card stat-card orange"><div className="stat-title">Vehicles</div><div className="stat-value">{dashStats.totalVehicles}</div></div>
          </div>
        </div>

        <div className="section">
          <div style={{ display:"grid", gridTemplateColumns:"1fr 1fr", gap:16 }}>
            <div className="card">
              <h3 style={{marginBottom:20}}>Orders by Status</h3>
              <div className="chart-bars">
                {Object.entries(byStatus).map(([status, count]) => (
                  <div key={status} className="chart-bar-wrap">
                    <div className="chart-bar-val">{count}</div>
                    <div className="chart-bar"
                      style={{ background: barColors[status] || "#6b7280", height: `${Math.max((count/maxVal)*90, 4)}px` }} />
                    <div className="chart-bar-label">{statusLabel[status] || status}</div>
                  </div>
                ))}
              </div>
            </div>
            <div className="card">
              <h3 style={{marginBottom:14}}>Recent Orders</h3>
              {(dashStats.recentOrders || []).length === 0
                ? <div className="empty-state"><p>No orders yet</p></div>
                : <table style={{width:"100%"}}>
                    <tbody>
                      {(dashStats.recentOrders || []).map(o => (
                        <tr key={o.id} style={{borderBottom:"1px solid #f3f4f6"}}>
                          <td style={{padding:"8px 0"}}><span className="tag">#{o.id}</span></td>
                          <td style={{padding:"8px 4px", fontSize:12}}>{o.customerName}</td>
                          <td style={{padding:"8px 0"}}><span className={`status status-${o.status}`} style={{fontSize:10}}>{statusLabel[o.status]}</span></td>
                          <td style={{padding:"8px 0", textAlign:"right"}} className="price">{formatPrice(o.totalPrice)}</td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
              }
            </div>
          </div>
        </div>
      </>
    );
  };

  const renderOrders = () => (
    <>
      <div className="section">
        <div className="stats-grid">
          {Object.entries({ PENDING:"Pending", APPROVED:"Approved", IN_PROGRESS:"In Progress", COMPLETED:"Completed" }).map(([s, label]) => (
            <div key={s} className="card stat-card" style={{borderLeftColor: {PENDING:"#d97706",APPROVED:"#2563eb",IN_PROGRESS:"#0369a1",COMPLETED:"#059669"}[s]}}>
              <div className="stat-title">{label}</div>
              <div className="stat-value">{orders.filter(o=>o.status===s).length}</div>
            </div>
          ))}
        </div>
      </div>

      <div className="section">
        <h3>All Orders</h3>
        <div className="card table-wrapper">
          {orders.length === 0
            ? <div className="empty-state"><div className="empty-icon">📋</div><p>No orders yet</p></div>
            : <table>
                <thead><tr>
                  <th>#</th><th>Customer</th><th>Vehicle</th><th>Service</th><th>Date</th>
                  <th>Status</th><th>Price</th><th>Mechanic</th><th>Actions</th>
                </tr></thead>
                <tbody>
                  {orders.map(o => (
                    <tr key={o.id}>
                      <td><span className="tag">{o.id}</span></td>
                      <td><strong>{o.customerName}</strong></td>
                      <td>{o.vehicleBrand} {o.vehicleModel}<br/><span className="label-muted">{o.vehicleLicensePlate}</span></td>
                      <td>{o.serviceTypeName}</td>
                      <td>{o.scheduledDate || "—"}</td>
                      <td><span className={`status status-${o.status}`}>{statusLabel[o.status]}</span></td>
                      <td><span className="price">{formatPrice(o.totalPrice)}</span></td>
                      <td>
                        <select style={{fontSize:12, padding:"4px 6px", borderRadius:6, border:"1px solid #e5e7eb", maxWidth:160}}
                          value={o.mechanicId || ""}
                          onChange={e => e.target.value && assignMechanic(o.id, Number(e.target.value))}>
                          <option value="">— Assign —</option>
                          {mechanics.map(m => (
                            <option key={m.id} value={m.id}>
                              {m.fullName}{o.suggestedMechanicId === m.id ? " ⭐" : ""}
                            </option>
                          ))}
                        </select>
                        {!o.mechanicId && o.suggestedMechanicName && (
                          <div className="label-muted" style={{fontSize:11, marginTop:2}}>
                            ⭐ Suggested: {o.suggestedMechanicName}
                          </div>
                        )}
                        {o.mechanicId && (
                          <div style={{fontSize:11, marginTop:2, color:"#059669", fontWeight:600}}>
                            ✓ {o.mechanicName}
                          </div>
                        )}
                      </td>
                      <td>
                        <div className="actions-cell">
                          {o.status === "PENDING" && (
                            o.mechanicId
                              ? <button className="btn btn-sm tag-teal" style={{background:"#dbeafe",color:"#1e40af",border:"none"}} onClick={() => changeStatus(o.id,"APPROVED")}>Approve</button>
                              : <button className="btn btn-sm" style={{background:"#f3f4f6",color:"#9ca3af",border:"none",cursor:"not-allowed"}} disabled title="Assign mechanic first">🔒 Approve</button>
                          )}
                          {o.status === "APPROVED" && <button className="btn btn-sm" style={{background:"#e0f2fe",color:"#0369a1",border:"none"}} onClick={() => changeStatus(o.id,"IN_PROGRESS")}>Start</button>}
                          {o.status === "IN_PROGRESS" && <button className="btn btn-sm tag-green" style={{background:"#dcfce7",color:"#166534",border:"none"}} onClick={() => changeStatus(o.id,"COMPLETED")}>Complete</button>}
                          {(o.status === "PENDING" || o.status === "APPROVED") && <button className="btn btn-sm" style={{background:"#fee2e2",color:"#991b1b",border:"none"}} onClick={() => changeStatus(o.id,"CANCELLED")}>Cancel</button>}
                          {o.status === "COMPLETED" && <button className="btn btn-sm" style={{background:"#f3f4f6",color:"#374151",border:"none"}} onClick={() => generateInvoice(o.id)}>📄 Invoice</button>}
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
          }
        </div>
      </div>
    </>
  );

  const renderServiceTypes = () => (
    <>
      <div className="section">
        <h3>Add New Service Type</h3>
        <div className="card">
          <form onSubmit={submitServiceType}>
            <div style={{ display:"grid", gridTemplateColumns:"1fr 1fr", gap:"0 16px" }}>
              <div className="form-group">
                <label>Name</label>
                <input className="form-control" value={newServiceType.name} onChange={e => setNewServiceType(p=>({...p,name:e.target.value}))} required placeholder="Oil Change" />
              </div>
              <div className="form-group">
                <label>Base Price (UZS)</label>
                <input type="number" className="form-control" value={newServiceType.basePrice} onChange={e => setNewServiceType(p=>({...p,basePrice:e.target.value}))} required placeholder="250000" />
              </div>
            </div>
            <div className="form-group">
              <label>Responsible Mechanic <span style={{color:"var(--danger)"}}>*</span></label>
              <select className="form-control" value={newServiceType.defaultMechanicId}
                onChange={e => setNewServiceType(p=>({...p,defaultMechanicId:e.target.value}))} required>
                <option value="">Select mechanic</option>
                {mechanics.map(m => <option key={m.id} value={m.id}>{m.fullName}</option>)}
              </select>
              {mechanics.length === 0 && (
                <div className="label-muted" style={{color:"var(--danger)"}}>
                  ⚠️ First add a mechanic from "Add Staff" section
                </div>
              )}
            </div>
            <div className="form-group">
              <label>Description</label>
              <textarea className="form-control" value={newServiceType.description} onChange={e => setNewServiceType(p=>({...p,description:e.target.value}))} placeholder="Brief description of the service..." />
            </div>
            <button className="btn btn-primary" type="submit">Save</button>
          </form>
        </div>
      </div>
      <div className="section">
        <h3>Service Types List</h3>
        <div className="card table-wrapper">
          {serviceTypes.length === 0
            ? <div className="empty-state"><div className="empty-icon">🛠️</div><p>No service types yet</p></div>
            : <table>
                <thead><tr><th>#</th><th>Name</th><th>Description</th><th>Responsible Mechanic</th><th>Base Price</th></tr></thead>
                <tbody>
                  {serviceTypes.map(s => (
                    <tr key={s.id}>
                      <td><span className="tag">{s.id}</span></td>
                      <td><strong>{s.name}</strong></td>
                      <td>{s.description || "—"}</td>
                      <td>{s.defaultMechanic ? <span style={{color:"#059669",fontWeight:600}}>👷 {s.defaultMechanic.fullName}</span> : <span className="label-muted">—</span>}</td>
                      <td><span className="price">{formatPrice(s.basePrice)}</span></td>
                    </tr>
                  ))}
                </tbody>
              </table>
          }
        </div>
      </div>
    </>
  );

  const renderUsers = () => (
    <div className="section">
      <h3>Mechanics List</h3>
      <div className="card table-wrapper">
        {mechanics.length === 0
          ? <div className="empty-state"><div className="empty-icon">👷</div><p>No mechanics yet</p></div>
          : <table>
              <thead><tr><th>#</th><th>Full Name</th><th>Email</th><th>Role</th><th>Status</th></tr></thead>
              <tbody>
                {mechanics.map(m => (
                  <tr key={m.id}>
                    <td><span className="tag">{m.id}</span></td>
                    <td><strong>{m.fullName}</strong></td>
                    <td>{m.email}</td>
                    <td><span className="tag tag-teal">{m.role}</span></td>
                    <td><span className={`tag ${m.active ? "tag-green" : ""}`}>{m.active ? "✅ Active" : "❌ Inactive"}</span></td>
                  </tr>
                ))}
              </tbody>
            </table>
        }
      </div>
    </div>
  );

  const renderStaff = () => {
    const staff = allUsers;
    return (
      <>
        <div className="section">
          <h3>Add New Staff</h3>
          <div className="card">
            <form onSubmit={submitStaff}>
              <div style={{ display:"grid", gridTemplateColumns:"1fr 1fr", gap:"0 16px" }}>
                <div className="form-group">
                  <label>Full Name</label>
                  <input className="form-control" value={staffForm.fullName} onChange={e=>setStaffForm(p=>({...p,fullName:e.target.value}))} required placeholder="John Smith" />
                </div>
                <div className="form-group">
                  <label>Email</label>
                  <input type="email" className="form-control" value={staffForm.email} onChange={e=>setStaffForm(p=>({...p,email:e.target.value}))} required placeholder="john@vehicle.uz" />
                </div>
                <div className="form-group">
                  <label>Password</label>
                  <div style={{ position: "relative" }}>
                    <input
                      type={showStaffPass ? "text" : "password"}
                      className="form-control"
                      value={staffForm.password}
                      onChange={e=>setStaffForm(p=>({...p,password:e.target.value}))}
                      style={{ paddingRight: 44 }}
                      required
                      placeholder="Min 6 characters"
                    />
                    <button
                      type="button"
                      onClick={() => setShowStaffPass(p => !p)}
                      style={{
                        position:"absolute", right:10, top:"50%",
                        transform:"translateY(-50%)", background:"none",
                        border:"none", cursor:"pointer", padding:4,
                        color:"var(--text-muted)", display:"flex", alignItems:"center"
                      }}
                      title={showStaffPass ? "Hide password" : "Show password"}
                    >
                      {showStaffPass ? (
                        <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                          <path d="M17.94 17.94A10.07 10.07 0 0112 20c-7 0-11-8-11-8a18.45 18.45 0 015.06-5.94"/>
                          <path d="M9.9 4.24A9.12 9.12 0 0112 4c7 0 11 8 11 8a18.5 18.5 0 01-2.16 3.19"/>
                          <line x1="1" y1="1" x2="23" y2="23"/>
                        </svg>
                      ) : (
                        <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                          <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/>
                          <circle cx="12" cy="12" r="3"/>
                        </svg>
                      )}
                    </button>
                  </div>
                </div>
                <div className="form-group">
                  <label>Role</label>
                  <select className="form-control" value={staffForm.role} onChange={e=>setStaffForm(p=>({...p,role:e.target.value}))}>
                    <option value="MECHANIC">MECHANIC</option>
                  </select>
                </div>
              </div>
              <button className="btn btn-primary" type="submit">Add Staff</button>
            </form>
          </div>
        </div>
        <div className="section">
          <h3>All Users</h3>
          <div className="card table-wrapper">
            {staff.length === 0
              ? <div className="empty-state"><div className="empty-icon">👥</div><p>No users yet</p></div>
              : <table>
                  <thead><tr><th>#</th><th>Full Name</th><th>Email</th><th>Role</th><th>Status</th></tr></thead>
                  <tbody>
                    {staff.map(s => (
                      <tr key={s.id}>
                        <td><span className="tag">{s.id}</span></td>
                        <td><strong>{s.fullName}</strong></td>
                        <td>{s.email}</td>
                        <td><span className={`tag ${s.role==="ADMIN"?"tag-orange":s.role==="MECHANIC"?"tag-teal":"tag-green"}`}>{s.role}</span></td>
                        <td><span className={`tag ${s.active?"tag-green":""}`}>{s.active ? "✅ Active" : "❌ Inactive"}</span></td>
                      </tr>
                    ))}
                  </tbody>
                </table>
            }
          </div>
        </div>
      </>
    );
  };

  let content;
  if (activeMenu === "dashboard") content = renderDashboard();
  else if (activeMenu === "serviceTypes") content = renderServiceTypes();
  else if (activeMenu === "users") content = renderUsers();
  else if (activeMenu === "staff") content = renderStaff();
  else content = renderOrders();

  return (
    <div>
      {info && <div className="info-text">{info}</div>}
      {error && <div className="error-text">{error}</div>}
      {content}
    </div>
  );
}

export default ManagerDashboard;
