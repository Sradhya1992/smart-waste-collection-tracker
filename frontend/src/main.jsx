import React, { useEffect, useMemo, useState } from "react";
import { createRoot } from "react-dom/client";
import "./styles.css";

const API_BASE = import.meta.env.VITE_API_BASE_URL || "http://localhost:8080";

const demoUsers = {
  RESIDENT: { email: "resident@demo.com", password: "password" },
  COLLECTOR: { email: "collector@demo.com", password: "password" },
  ADMIN: { email: "admin@demo.com", password: "password" },
};

function App() {
  const [currentUser, setCurrentUser] = useState(null);
  const [activeRole, setActiveRole] = useState("RESIDENT");
  const [pickups, setPickups] = useState([]);
  const [notifications, setNotifications] = useState([]);
  const [summary, setSummary] = useState(null);
  const [areas, setAreas] = useState({});
  const [message, setMessage] = useState("");
  const [loading, setLoading] = useState(false);
  const dashboardRole = currentUser?.role;

  async function request(path, options = {}) {
    const response = await fetch(`${API_BASE}${path}`, {
      headers: { "Content-Type": "application/json", ...(options.headers || {}) },
      ...options,
    });
    const text = await response.text();
    if (!response.ok) {
      throw new Error(text || `Request failed with ${response.status}`);
    }
    if (response.status === 204) {
      return null;
    }
    return text ? JSON.parse(text) : null;
  }

  async function login(role = activeRole) {
    setLoading(true);
    setMessage("");
    try {
      const result = await request("/api/users/login", {
        method: "POST",
        body: JSON.stringify(demoUsers[role]),
      });
      setCurrentUser(result.user);
      setActiveRole(result.user.role);
      setMessage(`Signed in as ${result.user.name}`);
    } catch (error) {
      setMessage("Could not sign in. Start the backend services and try again.");
    } finally {
      setLoading(false);
    }
  }

  function signOut() {
    setCurrentUser(null);
    setNotifications([]);
    setMessage("Signed out. Choose another role to continue.");
  }

  async function loadData() {
    setLoading(true);
    try {
      const [pickupRows, summaryData, areaData] = await Promise.all([
        request("/api/pickups"),
        request("/api/analytics/summary"),
        request("/api/analytics/area"),
      ]);
      setPickups(pickupRows);
      setSummary(summaryData);
      setAreas(areaData);
      if (currentUser) {
        setNotifications(await request(`/api/notifications/user/${currentUser.id}`));
      }
    } catch (error) {
      setMessage("Unable to load live data. Check whether the gateway and services are running.");
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadData();
  }, [currentUser?.id]);

  async function createPickup(formData) {
    const payload = Object.fromEntries(formData.entries());
    payload.residentId = currentUser?.id || 1;
    payload.residentName = currentUser?.name || "Guest Resident";
    payload.estimatedWeightKg = Number(payload.estimatedWeightKg);
    await request("/api/pickups", { method: "POST", body: JSON.stringify(payload) });
    await request("/api/notifications", {
      method: "POST",
      body: JSON.stringify({
        userId: payload.residentId,
        title: "Pickup scheduled",
        message: `${payload.wasteType.replace("_", " ")} pickup booked for ${payload.scheduledDate}.`,
      }),
    });
    setMessage("Pickup scheduled successfully.");
    await loadData();
  }

  async function assignPickup(id, route, collector) {
    setMessage("");
    try {
      const updatedPickup = await request(`/api/pickups/${id}/assign`, {
        method: "PUT",
        body: JSON.stringify({ assignedRoute: route, assignedCollector: collector }),
      });
      setPickups((rows) => rows.map((pickup) => pickup.id === id ? updatedPickup : pickup));
      setMessage(`Assigned ${route} to ${collector}.`);
      await loadData();
    } catch (error) {
      setMessage(`Assignment failed: ${error.message}`);
    }
  }

  async function updateStatus(id, status) {
    setMessage("");
    try {
      const updatedPickup = await request(`/api/pickups/${id}/status`, {
        method: "PUT",
        body: JSON.stringify({ status, notes: `Status updated to ${status}` }),
      });
      setPickups((rows) => rows.map((pickup) => pickup.id === id ? updatedPickup : pickup));
      setMessage(`Pickup marked as ${status.toLowerCase().replace("_", " ")}.`);
      await loadData();
    } catch (error) {
      setMessage(`Status update failed: ${error.message}`);
    }
  }

  const visiblePickups = useMemo(() => {
    if (dashboardRole === "RESIDENT" && currentUser) {
      return pickups.filter((pickup) => pickup.residentName === currentUser.name);
    }
    if (dashboardRole === "COLLECTOR" && currentUser) {
      return pickups.filter((pickup) => pickup.assignedCollector === currentUser.name);
    }
    if (dashboardRole === "ADMIN") {
      return pickups;
    }
    return [];
  }, [dashboardRole, currentUser, pickups]);

  const dashboardSummary = useMemo(() => {
    if (!currentUser) {
      return summary;
    }
    return {
      totalPickups: visiblePickups.length,
      collectedPickups: visiblePickups.filter((pickup) => pickup.status === "COLLECTED").length,
      missedPickups: visiblePickups.filter((pickup) => pickup.status === "MISSED").length,
      recyclablePickups: visiblePickups.filter((pickup) => pickup.wasteType === "RECYCLABLE" || pickup.wasteType === "E_WASTE").length,
      generalPickups: visiblePickups.filter((pickup) => pickup.wasteType === "GENERAL").length,
      organicPickups: visiblePickups.filter((pickup) => pickup.wasteType === "ORGANIC").length,
      estimatedWeightKg: visiblePickups
        .filter((pickup) => pickup.status === "COLLECTED")
        .reduce((total, pickup) => total + Number(pickup.estimatedWeightKg || 0), 0),
    };
  }, [currentUser, summary, visiblePickups]);

  return (
    <main>
      <header className="topbar">
        <div>
          <p className="eyebrow">Municipal services dashboard</p>
          <h1>Smart Waste Collection Tracker</h1>
        </div>
        <button onClick={loadData} disabled={loading}>Refresh</button>
      </header>

      <section className="login-band">
        <div className="role-tabs">
          {Object.keys(demoUsers).map((role) => (
            <button
              key={role}
              className={activeRole === role ? "active" : ""}
              disabled={Boolean(currentUser)}
              onClick={() => {
                setActiveRole(role);
                setMessage(`Selected ${role.toLowerCase()} demo account. Click sign in to continue.`);
              }}
            >
              {role.toLowerCase()}
            </button>
          ))}
        </div>
        {currentUser ? (
          <button className="primary" onClick={signOut}>Sign out</button>
        ) : (
          <button className="primary" onClick={() => login(activeRole)} disabled={loading}>
            Sign in with demo account
          </button>
        )}
        <span>{currentUser ? `${currentUser.name} - ${currentUser.role}` : "Use a demo account to show role-based screens"}</span>
      </section>

      {message && <p className="status">{message}</p>}

      <DashboardStats summary={dashboardSummary} areaCount={currentUser ? new Set(visiblePickups.map((pickup) => pickup.area)).size : Object.keys(areas).length} />

      <div className="workspace">
        <section className="panel wide">
          <div className="panel-title">
            <h2>Pickup Requests</h2>
            <span>{visiblePickups.length} records</span>
          </div>
          <PickupTable pickups={visiblePickups} activeRole={dashboardRole} onAssign={assignPickup} onStatus={updateStatus} />
        </section>

        <aside className="panel">
          {!currentUser && <SignedOutPanel activeRole={activeRole} />}
          {dashboardRole === "RESIDENT" && <ScheduleForm onSubmit={createPickup} />}
          {dashboardRole === "ADMIN" && <AdminTools areas={areas} />}
          {dashboardRole === "COLLECTOR" && <CollectorQueue pickups={visiblePickups} onStatus={updateStatus} />}
        </aside>
      </div>

      <section className="workspace lower">
        <div className="panel">
          <h2>Notifications</h2>
          <div className="notification-list">
            {(notifications.length ? notifications : seedNotifications()).map((item) => (
              <article key={item.id || item.title} className="notice">
                <strong>{item.title}</strong>
                <p>{item.message}</p>
              </article>
            ))}
          </div>
        </div>
        <div className="panel wide">
          <h2>Recycling Analytics</h2>
          <div className="bar-grid">
            <Bar label="Recyclable" value={summary?.recyclablePickups || 0} total={summary?.totalPickups || 1} />
            <Bar label="General" value={summary?.generalPickups || 0} total={summary?.totalPickups || 1} />
            <Bar label="Organic" value={summary?.organicPickups || 0} total={summary?.totalPickups || 1} />
            <Bar label="Missed" value={summary?.missedPickups || 0} total={summary?.totalPickups || 1} />
          </div>
        </div>
      </section>
    </main>
  );
}

function DashboardStats({ summary, areaCount }) {
  const stats = [
    ["Total pickups", summary?.totalPickups ?? 0],
    ["Collected", summary?.collectedPickups ?? 0],
    ["Missed", summary?.missedPickups ?? 0],
    ["Waste weight", `${summary?.estimatedWeightKg ?? 0} kg`],
    ["Areas covered", areaCount],
  ];
  return (
    <section className="stats">
      {stats.map(([label, value]) => (
        <article key={label}>
          <span>{label}</span>
          <strong>{value}</strong>
        </article>
      ))}
    </section>
  );
}

function SignedOutPanel({ activeRole }) {
  return (
    <div>
      <h2>Sign In Required</h2>
      <p className="helper-text">Selected role: {activeRole.toLowerCase()}. Sign in to view dashboard actions.</p>
    </div>
  );
}

function PickupTable({ pickups, activeRole, onAssign, onStatus }) {
  return (
    <div className="table-wrap">
      <table>
        <thead>
          <tr>
            <th>Resident</th>
            <th>Area</th>
            <th>Waste</th>
            <th>Date</th>
            <th>Status</th>
            <th>Route</th>
            <th>Action</th>
          </tr>
        </thead>
        <tbody>
          {pickups.length === 0 && (
            <tr>
              <td colSpan="7" className="empty-row">No pickup requests for this role yet.</td>
            </tr>
          )}
          {pickups.map((pickup) => (
            <tr key={pickup.id}>
              <td>{pickup.residentName}</td>
              <td>{pickup.area}</td>
              <td>{pickup.wasteType}</td>
              <td>{pickup.scheduledDate}</td>
              <td><span className={`badge ${pickup.status}`}>{pickup.status}</span></td>
              <td>{pickup.assignedRoute || "Unassigned"}</td>
              <td>
                {activeRole === "ADMIN" && (
                  <button
                    disabled={pickup.status === "COLLECTED" || pickup.status === "ASSIGNED"}
                    title={pickup.status === "COLLECTED" || pickup.status === "ASSIGNED" ? "This pickup is already assigned or completed" : "Assign route"}
                    onClick={() => onAssign(pickup.id, `${pickup.area} Priority Route`, "Amit Collector")}
                  >
                    Assign
                  </button>
                )}
                {activeRole === "COLLECTOR" && pickup.assignedRoute && pickup.status !== "COLLECTED" && (
                  <button onClick={() => onStatus(pickup.id, "COLLECTED")}>Complete</button>
                )}
                {activeRole === "COLLECTOR" && !pickup.assignedRoute && (
                  <span className="muted-action">Awaiting assignment</span>
                )}
                {activeRole === "RESIDENT" && pickup.status !== "MISSED" && (
                  <button onClick={() => onStatus(pickup.id, "MISSED")}>Report missed</button>
                )}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

function ScheduleForm({ onSubmit }) {
  async function submit(event) {
    event.preventDefault();
    await onSubmit(new FormData(event.currentTarget));
    event.currentTarget.reset();
  }

  return (
    <form onSubmit={submit} className="form-stack">
      <h2>Schedule Pickup</h2>
      <label>Address<input name="address" required placeholder="House 24, Green Park" /></label>
      <label>Area<input name="area" required placeholder="Green Park" /></label>
      <label>Waste Type
        <select name="wasteType" defaultValue="RECYCLABLE">
          <option value="GENERAL">General</option>
          <option value="RECYCLABLE">Recyclable</option>
          <option value="ORGANIC">Organic</option>
          <option value="HAZARDOUS">Hazardous</option>
          <option value="E_WASTE">E-waste</option>
        </select>
      </label>
      <label>Date<input name="scheduledDate" type="date" required /></label>
      <label>Time Slot<input name="timeSlot" required placeholder="08:00-10:00" /></label>
      <label>Estimated Weight<input name="estimatedWeightKg" type="number" min="1" defaultValue="4" /></label>
      <label>Notes<textarea name="notes" placeholder="Optional pickup instructions" /></label>
      <button className="primary" type="submit">Create Request</button>
    </form>
  );
}

function AdminTools({ areas }) {
  return (
    <div>
      <h2>Route Planning</h2>
      <div className="route-list">
        {Object.entries(areas).map(([area, count]) => (
          <article key={area}>
            <strong>{area}</strong>
            <span>{count} pickups</span>
          </article>
        ))}
      </div>
    </div>
  );
}

function CollectorQueue({ pickups, onStatus }) {
  return (
    <div>
      <h2>Collector Queue</h2>
      <div className="route-list">
        {pickups.filter((item) => item.status !== "COLLECTED").map((pickup) => (
          <article key={pickup.id}>
            <strong>{pickup.area}</strong>
            <span>{pickup.assignedRoute ? `${pickup.assignedRoute} - ${pickup.timeSlot}` : "Waiting for admin assignment"}</span>
            <button disabled={!pickup.assignedRoute} onClick={() => onStatus(pickup.id, "IN_PROGRESS")}>Start</button>
          </article>
        ))}
      </div>
    </div>
  );
}

function Bar({ label, value, total }) {
  const width = Math.round((value / Math.max(total, 1)) * 100);
  return (
    <div className="bar-row">
      <span>{label}</span>
      <div><i style={{ width: `${width}%` }} /></div>
      <strong>{value}</strong>
    </div>
  );
}

function seedNotifications() {
  return [
    { title: "Pickup status", message: "Live notifications appear here after login." },
    { title: "Admin update", message: "Route assignment notices are stored by the notification service." },
  ];
}

createRoot(document.getElementById("root")).render(<App />);
