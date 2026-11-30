const allocationHistory = [];

const form = document.getElementById("allocatorForm");
const output = document.getElementById("cppOutput");
const messageBox = document.getElementById("message");
const summaryOutput = document.getElementById("summaryOutput");
const downloadBtn = document.getElementById("downloadBtn");
const undoBtn = document.getElementById("undoBtn");

const isHttpOrigin =
  window.location.protocol === "http:" || window.location.protocol === "https:";
const isLiveServer = ["5500", "5501", "5173", "3000"].includes(window.location.port);
const apiBase = isHttpOrigin && !isLiveServer ? "" : "http://localhost:8080";

if (form) {
  form.addEventListener("submit", async function (e) {
    e.preventDefault();

    const disasterType = document.getElementById("disasterType").value;
    const location = document.getElementById("location").value.trim();
    const victims = parseInt(document.getElementById("victims").value, 10);
    const resources = parseInt(document.getElementById("resources").value, 10);

    messageBox.style.display = "none";
    summaryOutput.innerHTML = "";
    output.textContent = "";
    downloadBtn.style.display = "none";

    if (!disasterType || !location || isNaN(victims) || isNaN(resources)) {
      showMessage("Please fill all fields correctly.", "error");
      return;
    }
    if (victims <= 0) {
      showMessage("Number of victims must be greater than zero.", "error");
      return;
    }

    let allocated = Math.floor(resources / victims);
    let remainder = resources % victims;

    try {
      const response = await fetch(`${apiBase}/api/allocations/calculate`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ disasterType, location, victims, resources })
      });
      if (response.ok) {
        const result = await response.json();
        allocated = result.allocatedPerVictim;
        remainder = result.leftoverResources;
      }
    } catch (err) {
      console.warn("Backend allocation calculation unavailable, using local fallback:", err.message);
    }

    const summary = `<strong>Disaster:</strong> ${disasterType}<br>
                     <strong>Location:</strong> ${location}<br>
                     <strong>Each victim receives:</strong> ${allocated} units<br>
                     <strong>Leftover resources:</strong> ${remainder}`;
    summaryOutput.innerHTML = summary;

    const javaCode = `// Java 21 Spring Boot Resource Allocation Result
public record AllocationSummary(String disasterType, String location, int victims, int resources) {
    public int allocatedPerVictim() { return resources / victims; }
    public int leftover() { return resources % victims; }
}
// Result: ${disasterType} @ ${location} -> ${allocated} units/victim, ${remainder} leftover`;

    output.textContent = javaCode;
    downloadBtn.style.display = "block";

    allocationHistory.push({ disasterType, location, victims, resources });

    downloadBtn.onclick = () => {
      const blob = new Blob([javaCode], { type: "text/plain" });
      const url = URL.createObjectURL(blob);
      const a = document.createElement("a");
      a.href = url;
      a.download = `resource_allocation_${location}.java`;
      a.click();
      URL.revokeObjectURL(url);
    };
  });
}

if (undoBtn) {
  undoBtn.addEventListener("click", async () => {
    try {
      await fetch(`${apiBase}/api/allocations/undo`, { method: "POST" });
    } catch (err) {
      console.warn("Backend undo unavailable:", err.message);
    }
    if (allocationHistory.length > 0) {
      const last = allocationHistory.pop();
      document.getElementById("disasterType").value = last.disasterType;
      document.getElementById("location").value = last.location;
      document.getElementById("victims").value = last.victims;
      document.getElementById("resources").value = last.resources;
      showMessage("Last allocation restored.", "success");
    } else {
      showMessage("No previous allocations to undo.", "error");
    }
  });
}

function showMessage(text, type) {
  if (!messageBox) return;
  messageBox.textContent = text;
  messageBox.className = type;
  messageBox.style.display = "block";
}

class Node {
  constructor(name) {
    this.name = name;
    this.next = null;
  }
}

let head = null;

function addVictim() {
  const name = document.getElementById("victimName").value.trim();
  if (!name) return;
  const newNode = new Node(name);
  if (!head) head = newNode;
  else {
    let temp = head;
    while (temp.next) temp = temp.next;
    temp.next = newNode;
  }
  renderVictims();
  document.getElementById("victimName").value = "";
}

function renderVictims() {
  const ul = document.getElementById("victimList");
  if (!ul) return;
  ul.innerHTML = "";
  let temp = head;
  while (temp) {
    const li = document.createElement("li");
    li.textContent = temp.name;
    ul.appendChild(li);
    temp = temp.next;
  }
}

const treeData = {
  name: "India",
  children: [
    { name: "Maharashtra", children: [{ name: "Mumbai" }, { name: "Pune" }] },
    { name: "Gujarat", children: [{ name: "Ahmedabad" }, { name: "Surat" }] }
  ]
};

function renderTree(node, container) {
  if (!container) return;
  const el = document.createElement("div");
  el.textContent = node.name;
  container.appendChild(el);
  if (node.children) {
    const childContainer = document.createElement("div");
    childContainer.style.marginLeft = "20px";
    node.children.forEach(child => renderTree(child, childContainer));
    container.appendChild(childContainer);
  }
}

window.onload = function () {
  const treeContainer = document.getElementById("treeContainer");
  if (treeContainer) {
    renderTree(treeData, treeContainer);
  }
};

const graph = {
  A: { B: 2, C: 4 },
  B: { C: 1, D: 7 },
  C: { E: 3 },
  D: { F: 1 },
  E: { D: 2, F: 5 },
  F: {}
};

async function visualizeGraph() {
  const resultEl = document.getElementById("graphResult");
  if (!resultEl) return;
  try {
    const response = await fetch(`${apiBase}/api/routes/shortest`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ from: "A", to: "F", customGraph: graph })
    });
    if (response.ok) {
      const data = await response.json();
      resultEl.textContent = `Shortest path from A to F: ${data.totalDistance} (${data.path.join(" -> ")})`;
      return;
    }
  } catch (err) {
    console.warn("Backend Dijkstra unavailable:", err.message);
  }
  resultEl.textContent = "Unable to compute route.";
}

function toggleSidebar() {
  const sidebar = document.getElementById("mySidebar");
  if (!sidebar) return;
  sidebar.style.width = sidebar.style.width === "250px" ? "0" : "250px";
}

window.addEventListener("DOMContentLoaded", function () {
  const isLoggedIn =
    sessionStorage.getItem("sessionLoggedIn") === "true" ||
    localStorage.getItem("loggedIn") === "true";
  const navUserSlot = document.getElementById("nav-user-slot");
  if (isLoggedIn && navUserSlot) {
    navUserSlot.innerHTML = `
      <img src="tp-logo.png" alt="User Logo" style="
        height: 38px;
        width: 38px;
        border-radius: 50%;
        object-fit: cover;
        cursor: pointer;
      " title="Welcome!" />
    `;
  }
});
