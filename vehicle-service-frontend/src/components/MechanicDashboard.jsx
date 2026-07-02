import React, { useEffect, useState } from "react";
import api from "../api/api";

const formatPrice = n => n ? Number(n).toLocaleString("en-US") + " UZS" : "—";
const statusLabel = { PENDING:"Pending", APPROVED:"Approved", IN_PROGRESS:"In Progress", COMPLETED:"Completed", CANCELLED:"Cancelled" };

function MechanicDashboard({ user, activeMenu }) {
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(true);
  const [info, setInfo] = useState("");
  const [error, setError] = useState("");
  const [partsForm, setPartsForm] = useState({ orderId:"", partName:"", quantity:1, unitPrice:"" });

  const showInfo = msg => { setInfo(msg); setTimeout(() => setInfo(""), 5000); };
  const showError = msg => { setError(msg); setTimeout(() => setError(""), 5000); };

  const loadOrders = async () => {
    try {
      const res = await api.get(`/orders/mechanic/${user.id}`);
      setOrders(res.data);
    } catch (e) { console.error(e); }
    finally { setLoading(false); }
  };

  useEffect(() => { loadOrders(); }, []); // eslint-disable-line

  const changeStatus = async (orderId, status) => {
    try {
      await api.put(`/orders/${orderId}/status`, null, { params: { status } });
      showInfo(`✅ Order #${orderId} status updated → ${statusLabel[status]}`);
      await loadOrders();
    } catch (e) {
      showError(e.response?.data?.message || "Failed to update status");
    }
  };

  const addPart = async e => {
    e.preventDefault();
    try {
      await api.post("/orders/parts", {
        orderId: Number(partsForm.orderId),
        partName: partsForm.partName,
        quantity: Number(partsForm.quantity),
        unitPrice: Number(partsForm.unitPrice),
      });
      const total = Number(partsForm.quantity) * Number(partsForm.unitPrice);
      showInfo(`✅ Spare part added. ${formatPrice(total)} added to total.`);
      setPartsForm({ orderId:"", partName:"", quantity:1, unitPrice:"" });
      await loadOrders();
    } catch (e) {
      showError(e.response?.data?.message || "Failed to add spare part");
    }
  };

  if (loading) return <div className="loading-box"><div className="spinner"/><span>Loading...</span></div>;

  const inProgress = orders.filter(o => o.status === "IN_PROGRESS");
  const completed = orders.filter(o => o.status === "COMPLETED");

  const renderOrders = () => (
    <>
      <div className="section">
        <div className="card welcome-card">
          <h3>Mechanic Panel 🔧</h3>
          <p>Update work status on your assigned orders and record used spare parts.</p>
        </div>
      </div>

      <div className="section">
        <div className="stats-grid">
          <div className="card stat-card"><div className="stat-title">Total Orders</div><div className="stat-value">{orders.length}</div></div>
          <div className="card stat-card" style={{borderLeftColor:"#0369a1"}}><div className="stat-title">In Progress</div><div className="stat-value">{inProgress.length}</div></div>
          <div className="card stat-card green"><div className="stat-title">Completed</div><div className="stat-value">{completed.length}</div></div>
        </div>
      </div>

      <div className="section">
        <h3>My Assigned Orders</h3>
        <div className="card table-wrapper">
          {orders.length === 0
            ? <div className="empty-state"><div className="empty-icon">🔧</div><p>No orders assigned to you yet</p></div>
            : <table>
                <thead><tr>
                  <th>#</th><th>Customer</th><th>Vehicle</th><th>Service</th><th>Description</th><th>Status</th><th>Price</th><th>Actions</th>
                </tr></thead>
                <tbody>
                  {orders.map(o => (
                    <tr key={o.id}>
                      <td><span className="tag">{o.id}</span></td>
                      <td><strong>{o.customerName}</strong></td>
                      <td>
                        {o.vehicleBrand} {o.vehicleModel}
                        <br/><span className="label-muted">{o.vehicleLicensePlate}</span>
                      </td>
                      <td>{o.serviceTypeName}</td>
                      <td style={{maxWidth:150, fontSize:12, color:"#6b7280"}}>{o.description || "—"}</td>
                      <td><span className={`status status-${o.status}`}>{statusLabel[o.status]}</span></td>
                      <td><span className="price">{formatPrice(o.totalPrice)}</span></td>
                      <td>
                        <div className="actions-cell">
                          {o.status === "APPROVED" && (
                            <button className="btn btn-sm" style={{background:"#e0f2fe",color:"#0369a1",border:"none"}}
                              onClick={() => changeStatus(o.id, "IN_PROGRESS")}>
                              ▶ Start
                            </button>
                          )}
                          {o.status === "IN_PROGRESS" && (
                            <button className="btn btn-sm" style={{background:"#dcfce7",color:"#166534",border:"none"}}
                              onClick={() => changeStatus(o.id, "COMPLETED")}>
                              ✓ Complete
                            </button>
                          )}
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

  const renderParts = () => {
    const inProgressOrders = orders.filter(o => o.status === "IN_PROGRESS");
    return (
      <div className="section">
        <div className="card" style={{marginBottom:16, background:"#fff7ed", border:"1px solid #fed7aa"}}>
          <p style={{fontSize:13, color:"#92400e"}}>
            ⚠️ Spare parts can only be added to <strong>IN_PROGRESS</strong> orders.
            The part cost is automatically added to the order total.
          </p>
        </div>

        <h3>Add Spare Part</h3>
        <div className="card">
          {inProgressOrders.length === 0
            ? <div className="empty-state"><div className="empty-icon">⚙️</div><p>No orders in progress. First start an order using the "Start" button.</p></div>
            : <form onSubmit={addPart}>
                <div style={{ display:"grid", gridTemplateColumns:"1fr 1fr", gap:"0 16px" }}>
                  <div className="form-group" style={{gridColumn:"1/-1"}}>
                    <label>Order</label>
                    <select className="form-control" value={partsForm.orderId}
                      onChange={e => setPartsForm(p => ({...p, orderId: e.target.value}))} required>
                      <option value="">Select order</option>
                      {inProgressOrders.map(o => (
                        <option key={o.id} value={o.id}>
                          #{o.id} — {o.vehicleBrand} {o.vehicleModel} ({o.vehicleLicensePlate}) — {o.customerName}
                        </option>
                      ))}
                    </select>
                  </div>
                  <div className="form-group" style={{gridColumn:"1/-1"}}>
                    <label>Part Name</label>
                    <input className="form-control" value={partsForm.partName}
                      onChange={e => setPartsForm(p => ({...p, partName: e.target.value}))}
                      required placeholder="e.g. Engine Oil Castrol 5W-30" />
                  </div>
                  <div className="form-group">
                    <label>Quantity</label>
                    <input type="number" className="form-control" value={partsForm.quantity}
                      onChange={e => setPartsForm(p => ({...p, quantity: e.target.value}))}
                      required min="1" placeholder="1" />
                  </div>
                  <div className="form-group">
                    <label>Unit Price (UZS)</label>
                    <input type="number" className="form-control" value={partsForm.unitPrice}
                      onChange={e => setPartsForm(p => ({...p, unitPrice: e.target.value}))}
                      required min="0" placeholder="50000" />
                  </div>
                </div>
                {partsForm.quantity && partsForm.unitPrice && (
                  <div style={{padding:"10px 14px", background:"#f0fdf4", borderRadius:8, marginBottom:14, fontSize:13, color:"#166534", fontWeight:600}}>
                    Total addition: {formatPrice(Number(partsForm.quantity) * Number(partsForm.unitPrice))}
                  </div>
                )}
                <button className="btn btn-primary" type="submit">Save</button>
              </form>
          }
        </div>
      </div>
    );
  };

  return (
    <div>
      {info && <div className="info-text">{info}</div>}
      {error && <div className="error-text">{error}</div>}
      {activeMenu === "parts" ? renderParts() : renderOrders()}
    </div>
  );
}

export default MechanicDashboard;
