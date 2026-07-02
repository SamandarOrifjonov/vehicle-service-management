import React, { useEffect, useState } from "react";
import api from "../api/api";

const formatPrice = n => n ? Number(n).toLocaleString("uz-UZ") + " UZS" : "—";

// ===== 37 BRANDS, 400+ MODELS =====
const brandModelMap = {
  Chevrolet:   ["Cobalt","Nexia 3","Spark","Gentra","Malibu","Equinox","Tracker","Captiva","Cruze","Lacetti","Aveo","Orlando","Trailblazer","Tahoe","Suburban"],
  Daewoo:      ["Nexia","Nexia 2","Matiz","Lacetti","Gentra","Espero","Leganza","Nubira"],
  Toyota:      ["Camry","Corolla","RAV4","Land Cruiser","Land Cruiser Prado","Highlander","Yaris","Avalon","Venza","Fortuner","Hilux","4Runner","Sequoia","Sienna","Alphard","Crown"],
  Honda:       ["Accord","Civic","CR-V","HR-V","Pilot","Fit","Jazz","Odyssey","Ridgeline","Passport"],
  Nissan:      ["Qashqai","X-Trail","Juke","Patrol","Murano","Altima","Maxima","Sentra","Pathfinder","Armada","Navara","Note"],
  Mitsubishi:  ["Outlander","Eclipse Cross","ASX","Pajero","Pajero Sport","L200","Galant","Lancer"],
  Mazda:       ["CX-5","CX-9","CX-3","Mazda3","Mazda6","MX-5","BT-50"],
  Subaru:      ["Forester","Outback","Impreza","Legacy","XV","WRX","Ascent"],
  Lexus:       ["RX","LX","NX","GX","ES","IS","LS","UX","GS"],
  Infiniti:    ["QX80","QX60","QX50","Q50","Q60","QX30"],
  Hyundai:     ["Accent","Sonata","Elantra","Tucson","Santa Fe","Palisade","Creta","Venue","Kona","Ioniq","Azera","Porter","H-1"],
  Kia:         ["Rio","Cerato","Sportage","Sorento","Stinger","Telluride","Seltos","K5","K8","Carnival","Picanto","Niro","Mohave"],
  SsangYong:   ["Rexton","Tivoli","Korando","Musso","Actyon"],
  Genesis:     ["G70","G80","G90","GV70","GV80"],
  Volkswagen:  ["Polo","Golf","Passat","Tiguan","Touareg","Arteon","T-Roc","Touran","Sharan","Caddy","Amarok"],
  BMW:         ["1 Series","2 Series","3 Series","4 Series","5 Series","6 Series","7 Series","8 Series","X1","X2","X3","X4","X5","X6","X7","M3","M5"],
  Mercedes:    ["A-Class","B-Class","C-Class","E-Class","S-Class","CLA","CLS","GLA","GLB","GLC","GLE","GLS","G-Class","Sprinter","Vito"],
  Audi:        ["A1","A3","A4","A5","A6","A7","A8","Q2","Q3","Q5","Q7","Q8","TT","R8"],
  Opel:        ["Astra","Corsa","Insignia","Mokka","Grandland","Crossland","Zafira","Vectra"],
  Porsche:     ["Cayenne","Macan","Panamera","911","Taycan"],
  Renault:     ["Logan","Sandero","Duster","Megane","Clio","Captur","Koleos","Kadjar","Scenic","Talisman","Arkana"],
  Peugeot:     ["208","308","508","2008","3008","5008","Partner","Expert"],
  Citroen:     ["C3","C4","C5","Berlingo","Jumpy","C-Elysee"],
  Fiat:        ["Albea","Punto","Tipo","500","Doblo","Ducato","Linea","Egea"],
  "Land Rover":["Defender","Discovery","Discovery Sport","Range Rover","Range Rover Sport","Range Rover Evoque","Freelander"],
  Jaguar:      ["XE","XF","XJ","E-Pace","F-Pace","I-Pace"],
  Ford:        ["Focus","Fusion","Mustang","Explorer","Expedition","F-150","Ranger","Edge","Escape","EcoSport","Bronco"],
  Jeep:        ["Wrangler","Cherokee","Grand Cherokee","Compass","Renegade","Gladiator"],
  Cadillac:    ["Escalade","XT5","XT6","CT5","CT6"],
  Haval:       ["H6","H9","Jolion","F7","F7x","M6"],
  Chery:       ["Tiggo 4","Tiggo 7","Tiggo 8","Arrizo 5","Arrizo 6"],
  Geely:       ["Atlas","Coolray","Emgrand","Tugella","Okavango"],
  JAC:         ["S3","S4","S7","T8","T9"],
  BYD:         ["Han","Tang","Song Plus","Atto 3","Seal","Dolphin"],
  Changan:     ["CS35","CS55","CS75","CS85","Uni-T","Uni-K"],
  Lada:        ["Granta","Vesta","XRAY","Largus","Niva","Niva Travel","Priora","Kalina"],
  UAZ:         ["Patriot","Hunter","Pickup","Profi"],
};

// ===== CENTRAL ASIAN COUNTRIES =====
const COUNTRIES = {
  "Uzbekistan": {
    flag: "��🇿",
    example: "01A123BC",
    regions: [
      { name: "Tashkent City",           code: "01" },
      { name: "Tashkent Region",         code: "10" },
      { name: "Andijan Region",          code: "20" },
      { name: "Namangan Region",         code: "30" },
      { name: "Fergana Region",          code: "40" },
      { name: "Sirdarya Region",         code: "15" },
      { name: "Jizzakh Region",          code: "65" },
      { name: "Samarkand Region",        code: "60" },
      { name: "Kashkadarya Region",      code: "80" },
      { name: "Surkhandarya Region",     code: "90" },
      { name: "Bukhara Region",          code: "70" },
      { name: "Navoi Region",            code: "08" },
      { name: "Khorezm Region",          code: "97" },
      { name: "Karakalpakstan",          code: "05" },
    ],
  },
  "Kazakhstan": {
    flag: "🇰🇿",
    example: "A123BC01",
    regions: [
      { name: "Astana (Nur-Sultan)",     code: "Z" },
      { name: "Almaty City",             code: "A" },
      { name: "Almaty Region",           code: "B" },
      { name: "Akmola Region",           code: "C" },
      { name: "Aktobe Region",           code: "D" },
      { name: "Atyrau Region",           code: "E" },
      { name: "East Kazakhstan",         code: "F" },
      { name: "Jambyl Region",           code: "H" },
      { name: "West Kazakhstan",         code: "J" },
      { name: "Karagandy Region",        code: "K" },
      { name: "Kostanay Region",         code: "L" },
      { name: "Kyzylorda Region",        code: "M" },
      { name: "Mangystau Region",        code: "N" },
      { name: "Pavlodar Region",         code: "P" },
      { name: "North Kazakhstan",        code: "R" },
      { name: "Turkestan Region",        code: "S" },
      { name: "Shymkent City",           code: "T" },
    ],
  },
  "Kyrgyzstan": {
    flag: "🇰🇬",
    example: "B001KG01",
    regions: [
      { name: "Bishkek City",            code: "B" },
      { name: "Chui Region",             code: "C" },
      { name: "Jalal-Abad Region",       code: "J" },
      { name: "Issyk-Kul Region",        code: "I" },
      { name: "Naryn Region",            code: "N" },
      { name: "Osh Region",              code: "O" },
      { name: "Talas Region",            code: "T" },
      { name: "Batken Region",           code: "K" },
    ],
  },
  "Tajikistan": {
    flag: "🇹🇯",
    example: "01A123TJ",
    regions: [
      { name: "Dushanbe City",                      code: "01" },
      { name: "Sughd Region",                       code: "02" },
      { name: "Khatlon Region",                     code: "03" },
      { name: "Gorno-Badakhshan",                   code: "04" },
      { name: "Districts of Republican Subordination", code: "05" },
    ],
  },
  "Turkmenistan": {
    flag: "🇹🇲",
    example: "AG1A23TM",
    regions: [
      { name: "Ashgabat City",           code: "AG" },
      { name: "Ahal Region",             code: "AH" },
      { name: "Balkan Region",           code: "BA" },
      { name: "Dashoguz Region",         code: "DA" },
      { name: "Lebap Region",            code: "LE" },
      { name: "Mary Region",             code: "MA" },
    ],
  },
};

const colorOptions = ["White","Black","Silver","Gray","Blue","Red","Green","Yellow","Brown","Purple","Navy","Orange"];

const statusLabel = {
  PENDING:     "Pending",
  APPROVED:    "Approved",
  IN_PROGRESS: "In Progress",
  COMPLETED:   "Completed",
  CANCELLED:   "Cancelled",
};

function CustomerDashboard({ user, activeMenu }) {
  const [vehicles, setVehicles]       = useState([]);
  const [serviceTypes, setServiceTypes] = useState([]);
  const [orders, setOrders]           = useState([]);
  const [loading, setLoading]         = useState(true);
  const [info, setInfo]               = useState("");
  const [error, setError]             = useState("");

  // Order form
  const [orderForm, setOrderForm] = useState({
    vehicleId: "", serviceTypeId: "", scheduledDate: "", description: "",
  });

  // Vehicle form
  const [vehicleForm, setVehicleForm] = useState({
    brand: "", model: "", licensePlate: "", year: "", color: "",
  });

  // License plate states
  const [selectedCountry, setSelectedCountry] = useState("Uzbekistan");
  const [plateRegion, setPlateRegion]         = useState("");
  const [plateLetter, setPlateLetter]         = useState("");
  const [plateNumber, setPlateNumber]         = useState("");
  const [plateLetters2, setPlateLetters2]     = useState("");
  const [plateError, setPlateError]           = useState("");

  const currentRegions = COUNTRIES[selectedCountry]?.regions || [];

  // Build and validate license plate
  const buildAndValidatePlate = (region, letter, number, letters2) => {
    const plate = region + letter + number + letters2;
    setVehicleForm(p => ({ ...p, licensePlate: plate }));

    if (!region) return;

    if (letter && !/^[A-Z]$/.test(letter)) {
      setPlateError("Enter only 1 Latin letter");
      return;
    }
    if (number && !/^\d{1,3}$/.test(number)) {
      setPlateError("Enter only digits (3)");
      return;
    }
    if (letters2 && !/^[A-Z]{1,2}$/.test(letters2)) {
      setPlateError("Enter only Latin letters (2)");
      return;
    }

    setPlateError("");

    // Final validation when fully filled
    if (region && letter && number.length === 3 && letters2.length === 2) {
      const full = region + letter + number + letters2;
      const regex = /^[A-Z0-9]{2,3}[A-Z]\d{3}[A-Z]{2}$/;
      if (!regex.test(full)) {
        setPlateError("Invalid format! Example: " + COUNTRIES[selectedCountry]?.example);
      }
    }
  };

  const resetPlate = () => {
    setPlateRegion(""); setPlateLetter(""); setPlateNumber("");
    setPlateLetters2(""); setPlateError("");
    setVehicleForm(p => ({ ...p, licensePlate: "" }));
  };

  // Load data
  useEffect(() => {
    const load = async () => {
      setLoading(true);
      try {
        const [v, t, o] = await Promise.all([
          api.get(`/vehicles/customer/${user.id}`),
          api.get("/service-types"),
          api.get(`/orders/customer/${user.id}`),
        ]);
        setVehicles(v.data);
        setServiceTypes(t.data);
        setOrders(o.data);
      } catch (e) { console.error(e); }
      finally { setLoading(false); }
    };
    load();
  }, [user.id]);

  const showInfo  = msg => { setInfo(msg);  setTimeout(() => setInfo(""),  4000); };
  const showError = msg => { setError(msg); setTimeout(() => setError(""), 5000); };

  // Submit order
  const submitOrder = async e => {
    e.preventDefault();
    try {
      await api.post("/orders", {
        customerId:    user.id,
        vehicleId:     Number(orderForm.vehicleId),
        serviceTypeId: Number(orderForm.serviceTypeId),
        scheduledDate: orderForm.scheduledDate,
        description:   orderForm.description,
      });
      showInfo("✅ New order successfully submitted!");
      setOrderForm({ vehicleId: "", serviceTypeId: "", scheduledDate: "", description: "" });
      const res = await api.get(`/orders/customer/${user.id}`);
      setOrders(res.data);
    } catch (e) {
      showError(e.response?.data?.message || "Error creating order");
    }
  };

  // Add vehicle
  const submitVehicle = async e => {
    e.preventDefault();

    // License plate full validation
    if (!vehicleForm.licensePlate || plateError) {
      setPlateError("Enter a valid and complete license plate");
      return;
    }
    if (!plateLetter || plateNumber.length !== 3 || plateLetters2.length !== 2) {
      setPlateError("Fill all parts: letter + 3 digits + 2 letters");
      return;
    }

    try {
      await api.post("/vehicles", { ...vehicleForm, customerId: user.id });
      showInfo("✅ Vehicle successfully added!");
      setVehicleForm({ brand: "", model: "", licensePlate: "", year: "", color: "" });
      setSelectedCountry("Uzbekistan");
      resetPlate();
      const res = await api.get(`/vehicles/customer/${user.id}`);
      setVehicles(res.data);
    } catch (e) {
      showError(e.response?.data?.message || "Error adding vehicle");
    }
  };

  const completed  = orders.filter(o => o.status === "COMPLETED").length;
  const inProgress = orders.filter(o => o.status === "IN_PROGRESS").length;
  const pending    = orders.filter(o => o.status === "PENDING").length;

  if (loading) return <div className="loading-box"><div className="spinner"/><span>Loading...</span></div>;

  // ===== ORDERS PAGE =====
  const renderOrders = () => (
    <>
      <div className="section">
        <div className="card welcome-card">
          <div className="gold-line" />
          <h3>Welcome, {user.fullName} 👋</h3>
          <p>Place a service order online for your vehicle and track its status.</p>
        </div>
      </div>

      <div className="section">
        <div className="stats-grid">
          <div className="card stat-card">
            <div className="stat-title">Total</div>
            <div className="stat-value">{orders.length}</div>
          </div>
          <div className="card stat-card orange">
            <div className="stat-title">Pending</div>
            <div className="stat-value">{pending}</div>
          </div>
          <div className="card stat-card" style={{ borderLeftColor: "#0369a1" }}>
            <div className="stat-title">In Progress</div>
            <div className="stat-value">{inProgress}</div>
          </div>
          <div className="card stat-card green">
            <div className="stat-title">Completed</div>
            <div className="stat-value">{completed}</div>
          </div>
        </div>
      </div>

      <div className="section">
        <h3>New Order</h3>
        <div className="card">
          <form onSubmit={submitOrder}>
            <div className="form-group">
              <label>Vehicle</label>
              <select className="form-control" value={orderForm.vehicleId}
                onChange={e => setOrderForm(p => ({ ...p, vehicleId: e.target.value }))} required>
                <option value="">Select a vehicle</option>
                {vehicles.map(v => (
                  <option key={v.id} value={v.id}>
                    {v.brand} {v.model} — {v.licensePlate}
                  </option>
                ))}
              </select>
              {vehicles.length === 0 && (
                <div className="label-muted">⚠️ First add a vehicle from the 'My Vehicles' section</div>
              )}
            </div>
            <div className="form-group">
              <label>Service Type</label>
              <select className="form-control" value={orderForm.serviceTypeId}
                onChange={e => setOrderForm(p => ({ ...p, serviceTypeId: e.target.value }))} required>
                <option value="">Select a service</option>
                {serviceTypes.map(s => (
                  <option key={s.id} value={s.id}>{s.name} — {formatPrice(s.basePrice)}</option>
                ))}
              </select>
            </div>
            <div className="form-group">
              <label>Scheduled Date</label>
              <input type="date" className="form-control" value={orderForm.scheduledDate}
                onChange={e => setOrderForm(p => ({ ...p, scheduledDate: e.target.value }))} required />
            </div>
            <div className="form-group">
              <label>Issue Description</label>
              <textarea className="form-control" rows="3" value={orderForm.description}
                onChange={e => setOrderForm(p => ({ ...p, description: e.target.value }))}
                placeholder="e.g.: Oil change is due, 15,000 km driven..." />
            </div>
            <button className="btn btn-primary" type="submit">Submit Order →</button>
          </form>
        </div>
      </div>

      <div className="section">
        <h3>My Orders</h3>
        <div className="card table-wrapper">
          {orders.length === 0
            ? <div className="empty-state"><div className="empty-icon">��</div><p>No orders yet</p></div>
            : <table>
                <thead>
                  <tr>
                    <th>#</th><th>Vehicle</th><th>Service</th><th>Date</th><th>Status</th><th>Price</th>
                  </tr>
                </thead>
                <tbody>
                  {orders.map(o => (
                    <tr key={o.id}>
                      <td><span className="tag">{o.id}</span></td>
                      <td>
                        {o.vehicleBrand} {o.vehicleModel}
                        <br/><span className="label-muted">{o.vehicleLicensePlate}</span>
                      </td>
                      <td>{o.serviceTypeName}</td>
                      <td>{o.scheduledDate || "—"}</td>
                      <td><span className={`status status-${o.status}`}>{statusLabel[o.status] || o.status}</span></td>
                      <td><span className="price">{formatPrice(o.totalPrice)}</span></td>
                    </tr>
                  ))}
                </tbody>
              </table>
          }
        </div>
      </div>
    </>
  );

  // ===== VEHICLES PAGE =====
  const renderVehicles = () => {
    const models = vehicleForm.brand ? brandModelMap[vehicleForm.brand] : [];
    const isPlateComplete = plateRegion && plateLetter && plateNumber.length === 3 && plateLetters2.length === 2;

    return (
      <>
        <div className="section">
          <h3>Add Vehicle</h3>
          <div className="card">
            <form onSubmit={submitVehicle}>
              <div style={{ display: "grid", gridTemplateColumns: "1fr 1fr", gap: "0 16px" }}>

                {/* BRAND */}
                <div className="form-group">
                  <label>Brand</label>
                  <select className="form-control" value={vehicleForm.brand}
                    onChange={e => setVehicleForm(p => ({ ...p, brand: e.target.value, model: "" }))} required>
                    <option value="">Select brand</option>
                    {Object.keys(brandModelMap).map(b => <option key={b} value={b}>{b}</option>)}
                  </select>
                </div>

                {/* MODEL */}
                <div className="form-group">
                  <label>Model</label>
                  <select className="form-control" value={vehicleForm.model}
                    onChange={e => setVehicleForm(p => ({ ...p, model: e.target.value }))}
                    disabled={!vehicleForm.brand} required>
                    <option value="">{vehicleForm.brand ? "Select model" : "Select a brand first"}</option>
                    {models.map(m => <option key={m} value={m}>{m}</option>)}
                  </select>
                </div>

                {/* LICENSE PLATE */}
                <div className="form-group" style={{ gridColumn: "1/-1" }}>
                  <label>License Plate</label>

                  {/* 1. Country selection buttons */}
                  <div style={{ display: "flex", gap: 8, marginBottom: 10, flexWrap: "wrap" }}>
                    {Object.keys(COUNTRIES).map(country => (
                      <button
                        key={country}
                        type="button"
                        onClick={() => {
                          setSelectedCountry(country);
                          resetPlate();
                        }}
                        style={{
                          padding: "6px 14px", borderRadius: 20, cursor: "pointer",
                          fontSize: 13, fontWeight: 600, border: "2px solid",
                          borderColor:  selectedCountry === country ? "var(--primary)" : "var(--border)",
                          background:   selectedCountry === country ? "var(--primary-light)" : "white",
                          color:        selectedCountry === country ? "var(--primary)" : "var(--text-soft)",
                          transition:   "all 0.15s",
                        }}
                      >
                        {COUNTRIES[country].flag} {country}
                      </button>
                    ))}
                  </div>

                  {/* 2. Region selection */}
                  <select className="form-control" value={plateRegion}
                    style={{ marginBottom: 10 }}
                    onChange={e => {
                      setPlateRegion(e.target.value);
                      buildAndValidatePlate(e.target.value, plateLetter, plateNumber, plateLetters2);
                    }} required>
                    <option value="">Select region</option>
                    {currentRegions.map(r => (
                      <option key={r.code} value={r.code}>{r.name} — {r.code}</option>
                    ))}
                  </select>

                  {/* 3. Plate parts */}
                  {plateRegion && (
                    <div style={{ display: "flex", alignItems: "center", gap: 6, flexWrap: "wrap" }}>

                      {/* Region code — fixed */}
                      <div style={{
                        background: "var(--primary)", color: "white",
                        padding: "10px 14px", borderRadius: 8,
                        fontFamily: "monospace", fontWeight: 700,
                        fontSize: 17, letterSpacing: 2,
                        minWidth: 52, textAlign: "center",
                        userSelect: "none",
                      }}>
                        {plateRegion}
                      </div>

                      {/* 1 LETTER */}
                      <div style={{ display: "flex", flexDirection: "column", alignItems: "center", gap: 3 }}>
                        <input
                          className="form-control"
                          style={{ width: 52, textAlign: "center", fontFamily: "monospace", fontWeight: 700, fontSize: 17 }}
                          maxLength={1}
                          placeholder="A"
                          value={plateLetter}
                          onChange={e => {
                            const val = e.target.value.replace(/[^A-Za-z]/g, "").toUpperCase();
                            setPlateLetter(val);
                            buildAndValidatePlate(plateRegion, val, plateNumber, plateLetters2);
                          }}
                          required
                        />
                        <span style={{ fontSize: 10, color: "var(--text-muted)", fontWeight: 600 }}>LETTER</span>
                      </div>

                      {/* 3 DIGITS */}
                      <div style={{ display: "flex", flexDirection: "column", alignItems: "center", gap: 3 }}>
                        <input
                          className="form-control"
                          style={{ width: 80, textAlign: "center", fontFamily: "monospace", fontWeight: 700, fontSize: 17, letterSpacing: 3 }}
                          maxLength={3}
                          placeholder="123"
                          value={plateNumber}
                          onChange={e => {
                            const val = e.target.value.replace(/[^0-9]/g, "");
                            setPlateNumber(val);
                            buildAndValidatePlate(plateRegion, plateLetter, val, plateLetters2);
                          }}
                          required
                        />
                        <span style={{ fontSize: 10, color: "var(--text-muted)", fontWeight: 600 }}>NUMBER</span>
                      </div>

                      {/* 2 LETTERS */}
                      <div style={{ display: "flex", flexDirection: "column", alignItems: "center", gap: 3 }}>
                        <input
                          className="form-control"
                          style={{ width: 64, textAlign: "center", fontFamily: "monospace", fontWeight: 700, fontSize: 17, letterSpacing: 2 }}
                          maxLength={2}
                          placeholder="BC"
                          value={plateLetters2}
                          onChange={e => {
                            const val = e.target.value.replace(/[^A-Za-z]/g, "").toUpperCase();
                            setPlateLetters2(val);
                            buildAndValidatePlate(plateRegion, plateLetter, plateNumber, val);
                          }}
                          required
                        />
                        <span style={{ fontSize: 10, color: "var(--text-muted)", fontWeight: 600 }}>LETTER</span>
                      </div>
                    </div>
                  )}

                  {/* 4. Result display */}
                  {isPlateComplete && !plateError && (
                    <div style={{
                      marginTop: 10, padding: "10px 18px",
                      background: "var(--primary-light)", borderRadius: 8,
                      fontFamily: "monospace", fontWeight: 800,
                      fontSize: 20, letterSpacing: 5, color: "var(--primary)",
                      display: "inline-flex", alignItems: "center", gap: 12,
                      border: "2px solid var(--primary)",
                    }}>
                      <span style={{ fontSize: 24 }}>{COUNTRIES[selectedCountry]?.flag}</span>
                      {vehicleForm.licensePlate}
                      <span style={{ fontSize: 11, letterSpacing: 0, fontWeight: 600, opacity: 0.7 }}>✓ Valid</span>
                    </div>
                  )}

                  {/* 5. Error message */}
                  {plateError && (
                    <div style={{
                      marginTop: 8, padding: "8px 12px",
                      background: "#fef2f2", borderRadius: 8,
                      color: "var(--danger)", fontSize: 13, fontWeight: 600,
                      border: "1px solid #fecaca",
                    }}>
                      ⚠️ {plateError}
                    </div>
                  )}

                  {/* Format hint */}
                  <div className="label-muted" style={{ marginTop: 6 }}>
                    Example: {COUNTRIES[selectedCountry]?.example} &nbsp;•&nbsp;
                    {selectedCountry === "Uzbekistan" && "Region code + 1 letter + 3 digits + 2 letters"}
                    {selectedCountry === "Kazakhstan" && "Region letter + 3 digits + 2 letters + 2 digits"}
                    {selectedCountry === "Kyrgyzstan" && "Region letter + 3 digits + country code"}
                    {selectedCountry === "Tajikistan" && "Region code + 1 letter + 3 digits + country code"}
                    {selectedCountry === "Turkmenistan" && "Region code + digits"}
                  </div>
                </div>

                {/* YEAR */}
                <div className="form-group">
                  <label>Year of Manufacture</label>
                  <input type="number" className="form-control" value={vehicleForm.year}
                    onChange={e => setVehicleForm(p => ({ ...p, year: e.target.value }))}
                    placeholder="2020" min="1990" max="2026" />
                </div>

                {/* COLOR */}
                <div className="form-group">
                  <label>Color</label>
                  <select className="form-control" value={vehicleForm.color}
                    onChange={e => setVehicleForm(p => ({ ...p, color: e.target.value }))} required>
                    <option value="">Select color</option>
                    {colorOptions.map(c => <option key={c} value={c}>{c}</option>)}
                  </select>
                </div>

              </div>
              <button className="btn btn-primary" type="submit">Save Vehicle</button>
            </form>
          </div>
        </div>

        {/* VEHICLES LIST */}
        <div className="section">
          <h3>My Vehicles</h3>
          <div className="card table-wrapper">
            {vehicles.length === 0
              ? <div className="empty-state"><div className="empty-icon">🚗</div><p>No vehicles added yet</p></div>
              : <table>
                  <thead>
                    <tr>
                      <th>#</th><th>Brand / Model</th><th>License Plate</th><th>Year</th><th>Color</th>
                    </tr>
                  </thead>
                  <tbody>
                    {vehicles.map(v => (
                      <tr key={v.id}>
                        <td><span className="tag">{v.id}</span></td>
                        <td><strong>{v.brand}</strong> {v.model}</td>
                        <td>
                          <span className="plate-input" style={{ fontSize: 14, letterSpacing: 2 }}>
                            {v.licensePlate}
                          </span>
                        </td>
                        <td>{v.year || "—"}</td>
                        <td>{v.color || "—"}</td>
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

  return (
    <div>
      {info  && <div className="info-text">{info}</div>}
      {error && <div className="error-text">{error}</div>}
      {activeMenu === "vehicles" ? renderVehicles() : renderOrders()}
    </div>
  );
}

export default CustomerDashboard;
