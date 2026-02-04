import React, { useEffect, useMemo, useState } from "react";
import keycloak from "./keycloak";
import { api } from "./api";

export default function App() {
  const [tab, setTab] = useState("leave");
  const [message, setMessage] = useState("");

  const username = useMemo(() => keycloak.tokenParsed?.preferred_username ?? "unknown", []);
  const roles = useMemo(() => keycloak.tokenParsed?.realm_access?.roles ?? [], []);
  const isEmployee = roles.includes("EMPLOYEE");
  const isManager = roles.includes("MANAGER");
  const isHr = roles.includes("HR");

  // Leave form
  const today = new Date().toISOString().slice(0, 10);
  const [leaveStart, setLeaveStart] = useState(today);
  const [leaveEnd, setLeaveEnd] = useState(today);
  const [leaveReason, setLeaveReason] = useState("Planned leave");

  const [myLeaves, setMyLeaves] = useState([]);
  const [pendingLeaves, setPendingLeaves] = useState([]);
  const [allLeaves, setAllLeaves] = useState([]);

  // Timesheet form
  const [weekStart, setWeekStart] = useState(today);
  const [totalHours, setTotalHours] = useState(40);
  const [notes, setNotes] = useState("Worked on tasks");
  const [myTimesheets, setMyTimesheets] = useState([]);
  const [pendingTimesheets, setPendingTimesheets] = useState([]);

  const refresh = async () => {
    setMessage("");
    try {
      if (isEmployee) {
        const leaves = await api.get("/api/leaves/my");
        setMyLeaves(leaves.data);
        const ts = await api.get("/api/timesheets/my");
        setMyTimesheets(ts.data);
      }
      if (isManager) {
        const pending = await api.get("/api/leaves/pending");
        setPendingLeaves(pending.data);
        const pendingTs = await api.get("/api/timesheets/pending");
        setPendingTimesheets(pendingTs.data);
        const all = await api.get("/api/leaves");
        setAllLeaves(all.data);
      }
      if (isHr && !isManager) {
        const all = await api.get("/api/leaves");
        setAllLeaves(all.data);
      }
    } catch (e) {
      setMessage(e?.response?.data?.message || e?.message || "Failed to load data");
    }
  };

  useEffect(() => { refresh(); }, []); // eslint-disable-line

  const submitLeave = async () => {
    setMessage("");
    try {
      await api.post("/api/leaves", { startDate: leaveStart, endDate: leaveEnd, reason: leaveReason });
      setMessage("Leave submitted.");
      await refresh();
    } catch (e) {
      setMessage(e?.response?.data?.message || e?.message || "Failed to submit leave");
    }
  };

  const decideLeave = async (id, approve) => {
    setMessage("");
    try {
      await api.post(`/api/leaves/${id}/decision`, { approve, comment: approve ? "Approved" : "Rejected" });
      setMessage(`Leave ${approve ? "approved" : "rejected"}.`);
      await refresh();
    } catch (e) {
      setMessage(e?.response?.data?.message || e?.message || "Failed to decide leave");
    }
  };

  const submitTimesheet = async () => {
    setMessage("");
    try {
      await api.post("/api/timesheets", { weekStart, totalHours: Number(totalHours), notes });
      setMessage("Timesheet submitted.");
      await refresh();
    } catch (e) {
      setMessage(e?.response?.data?.message || e?.message || "Failed to submit timesheet");
    }
  };

  const decideTimesheet = async (id, approve) => {
    setMessage("");
    try {
      await api.post(`/api/timesheets/${id}/decision`, { approve, comment: approve ? "OK" : "Fix issues" });
      setMessage(`Timesheet ${approve ? "approved" : "rejected"}.`);
      await refresh();
    } catch (e) {
      setMessage(e?.response?.data?.message || e?.message || "Failed to decide timesheet");
    }
  };

  return (
    <div style={{ fontFamily: "system-ui", padding: 16, maxWidth: 1100, margin: "0 auto" }}>
      <h2>Leave & Timesheet Portal</h2>

      <div style={{ display: "flex", gap: 12, alignItems: "center", flexWrap: "wrap" }}>
        <div>Logged in as: <b>{username}</b></div>
        <div>Roles: <b>{roles.join(", ") || "none"}</b></div>
        <button onClick={() => keycloak.logout({ redirectUri: window.location.origin })}>Logout</button>
        <button onClick={refresh}>Refresh</button>
      </div>

      <div style={{ marginTop: 12, display: "flex", gap: 8 }}>
        <button onClick={() => setTab("leave")} disabled={tab === "leave"}>Leave</button>
        <button onClick={() => setTab("timesheet")} disabled={tab === "timesheet"}>Timesheet</button>
      </div>

      {message ? (
        <div style={{ marginTop: 12, padding: 10, border: "1px solid #ccc", borderRadius: 10 }}>
          {message}
        </div>
      ) : null}

      {tab === "leave" ? (
        <section style={{ marginTop: 16 }}>
          <h3>Leave</h3>

          {isEmployee ? (
            <Card title="Submit Leave (Employee)">
              <div style={{ display: "flex", gap: 8, flexWrap: "wrap" }}>
                <label>Start: <input type="date" value={leaveStart} onChange={(e) => setLeaveStart(e.target.value)} /></label>
                <label>End: <input type="date" value={leaveEnd} onChange={(e) => setLeaveEnd(e.target.value)} /></label>
                <input style={{ minWidth: 280 }} value={leaveReason} onChange={(e) => setLeaveReason(e.target.value)} placeholder="Reason" />
                <button onClick={submitLeave}>Submit</button>
              </div>
            </Card>
          ) : null}

          {isEmployee ? (
            <Card title="My Leaves">
              <List items={myLeaves} renderItem={(r) => (
                <div><b>#{r.id}</b> {r.startDate} → {r.endDate} | <b>{r.status}</b> | {r.reason}</div>
              )}/>
            </Card>
          ) : null}

          {isManager ? (
            <Card title="Pending Leaves (Manager)">
              <List items={pendingLeaves} renderItem={(r) => (
                <div style={{ display: "flex", gap: 8, alignItems: "center", flexWrap: "wrap" }}>
                  <div style={{ minWidth: 520 }}>
                    <b>#{r.id}</b> {r.employeeUsername}: {r.startDate} → {r.endDate} | {r.reason}
                  </div>
                  <button onClick={() => decideLeave(r.id, true)}>Approve</button>
                  <button onClick={() => decideLeave(r.id, false)}>Reject</button>
                </div>
              )}/>
            </Card>
          ) : null}

          {(isHr || isManager) ? (
            <Card title="All Leaves (HR/Manager)">
              <List items={allLeaves} renderItem={(r) => (
                <div>
                  <b>#{r.id}</b> {r.employeeUsername}: {r.startDate} → {r.endDate} | <b>{r.status}</b>
                  {r.managerUsername ? ` | decided by ${r.managerUsername}` : ""}
                </div>
              )}/>
            </Card>
          ) : null}
        </section>
      ) : null}

      {tab === "timesheet" ? (
        <section style={{ marginTop: 16 }}>
          <h3>Timesheet</h3>

          {isEmployee ? (
            <Card title="Submit Timesheet (Employee)">
              <div style={{ display: "flex", gap: 8, flexWrap: "wrap" }}>
                <label>Week start: <input type="date" value={weekStart} onChange={(e) => setWeekStart(e.target.value)} /></label>
                <label>Total hours: <input type="number" value={totalHours} onChange={(e) => setTotalHours(e.target.value)} /></label>
                <input style={{ minWidth: 280 }} value={notes} onChange={(e) => setNotes(e.target.value)} placeholder="Notes" />
                <button onClick={submitTimesheet}>Submit</button>
              </div>
            </Card>
          ) : null}

          {isEmployee ? (
            <Card title="My Timesheets">
              <List items={myTimesheets} renderItem={(t) => (
                <div><b>#{t.id}</b> Week: {t.weekStart} | Hours: {t.totalHours} | <b>{t.status}</b></div>
              )}/>
            </Card>
          ) : null}

          {isManager ? (
            <Card title="Pending Timesheets (Manager)">
              <List items={pendingTimesheets} renderItem={(t) => (
                <div style={{ display: "flex", gap: 8, alignItems: "center", flexWrap: "wrap" }}>
                  <div style={{ minWidth: 520 }}>
                    <b>#{t.id}</b> {t.employeeUsername}: Week {t.weekStart} | Hours {t.totalHours}
                  </div>
                  <button onClick={() => decideTimesheet(t.id, true)}>Approve</button>
                  <button onClick={() => decideTimesheet(t.id, false)}>Reject</button>
                </div>
              )}/>
            </Card>
          ) : null}
        </section>
      ) : null}

      <p style={{ marginTop: 18, color: "#555" }}>
        Tip: Login as employee1/manager1/hr1 to see role-based screens.
      </p>
    </div>
  );
}

function Card({ title, children }) {
  return (
    <div style={{ border: "1px solid #ddd", borderRadius: 12, padding: 12, marginBottom: 16 }}>
      <h4 style={{ marginTop: 0 }}>{title}</h4>
      {children}
    </div>
  );
}

function List({ items, renderItem }) {
  if (!items || items.length === 0) return <div style={{ color: "#777" }}>No records.</div>;
  return (
    <div style={{ display: "grid", gap: 10 }}>
      {items.map((x) => (
        <div key={x.id} style={{ padding: 10, border: "1px solid #f0f0f0", borderRadius: 10 }}>
          {renderItem(x)}
        </div>
      ))}
    </div>
  );
}
