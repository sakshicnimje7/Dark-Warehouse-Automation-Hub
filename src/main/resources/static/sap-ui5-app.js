function stringifyPayload(payload) {
  return typeof payload === "string" ? payload : JSON.stringify(payload, null, 2);
}

async function parseResponse(response) {
  const contentType = response.headers.get("content-type") || "";
  if (contentType.includes("application/json")) {
    return response.json();
  }
  return response.text();
}

sap.ui.getCore().attachInit(function () {
  const baseUrl = globalThis.location.origin;
  const JSONModel = sap.ui.model.json.JSONModel;
  const MessageToast = sap.m.MessageToast;

  const model = new JSONModel({
    serviceStatus: "connected",
    endpointCount: 4,
    lastAction: "Ready",
    lastActionState: "None",
    apiPreview: "{}"
  });

  const app = new sap.m.App();

  const resultArea = new sap.m.TextArea({
    width: "100%",
    rows: 13,
    editable: false,
    value: "Ready. Trigger an operation to inspect response payloads.",
    growing: true,
    growingMaxLines: 20
  }).addStyleClass("ewmConsole");

  function printResult(title, payload, state) {
    const formatted = stringifyPayload(payload);
    resultArea.setValue("[" + new Date().toLocaleTimeString() + "] " + title + "\n" + formatted);
    model.setProperty("/lastAction", title);
    model.setProperty("/lastActionState", state || "Information");
    model.setProperty("/apiPreview", formatted);
  }

  function appendResult(title, payload, state) {
    const currentValue = resultArea.getValue() || "";
    const formatted = stringifyPayload(payload);
    const line = "[" + new Date().toLocaleTimeString() + "] " + title + "\n" + formatted;
    resultArea.setValue(line + "\n\n" + currentValue);
    model.setProperty("/lastAction", title);
    model.setProperty("/lastActionState", state || "Information");
    model.setProperty("/apiPreview", formatted);
  }

  function connectRealtimeStream() {
    if (!globalThis.EventSource) {
      appendResult("Realtime Stream Unsupported", "This browser does not support server-sent events.", "Warning");
      return;
    }

    const eventSource = new EventSource(baseUrl + "/api/ewm/events");

    eventSource.addEventListener("ewm-event", function (event) {
      try {
        const payload = JSON.parse(event.data);
        const stage = payload.stage ? payload.stage + " | " : "";
        appendResult("Realtime " + stage + payload.action, payload.payload, "Information");
      } catch (err) {
        appendResult("Realtime Event Parse Error", err.message, "Warning");
      }
    });

    eventSource.onerror = function () {
      appendResult("Realtime Stream", "Connection interrupted. Refresh page to reconnect stream.", "Warning");
      eventSource.close();
    };
  }

  async function callGet(path) {
    const response = await fetch(baseUrl + path, { method: "GET" });
    const data = await parseResponse(response);
    if (!response.ok) {
      throw new Error("HTTP " + response.status + " | " + stringifyPayload(data));
    }
    return data;
  }

  async function callPost(path, body) {
    const response = await fetch(baseUrl + path, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(body)
    });

    const data = await parseResponse(response);
    if (!response.ok) {
      throw new Error("HTTP " + response.status + " | " + stringifyPayload(data));
    }
    return data;
  }

  const shellHeader = new sap.m.Bar({
    contentLeft: [
      new sap.m.Avatar({
        displayShape: "Square",
        icon: "sap-icon://shipping-status"
      })
    ],
    contentMiddle: [
      new sap.m.Title({ text: "Dark Warehouse Automation Hub | SAP UI5 Control Tower", level: "H3" })
    ],
    contentRight: [
      new sap.m.Button({
        icon: "sap-icon://refresh",
        text: "Refresh API Status",
        type: "Transparent",
        press: async function () {
          try {
            const data = await callGet("/api/ewm");
            printResult("API Status Refreshed", data, "Success");
            MessageToast.show("Backend status refreshed");
          } catch (err) {
            printResult("API Status Error", err.message, "Error");
          }
        }
      })
    ]
  });

  const statusStrip = new sap.m.MessageStrip({
    text: "SAP-oriented cockpit: sectioned endpoint testing for EWM lifecycle operations.",
    type: "Information",
    showIcon: true,
    showCloseButton: false
  });

  const kpiBox1 = new sap.m.VBox({
    items: [
      new sap.m.ObjectStatus({ title: "Service", text: "{/serviceStatus}", state: "Success", icon: "sap-icon://connected" }),
      new sap.m.Text({ text: "Spring Boot + SAP UI5 cockpit link health" })
    ]
  }).addStyleClass("ewmKpiBox");

  const kpiBox2 = new sap.m.VBox({
    items: [
      new sap.m.ObjectNumber({ number: "{/endpointCount}", unit: "Endpoints" }),
      new sap.m.Text({ text: "Clickable operations in this cockpit" })
    ]
  }).addStyleClass("ewmKpiBox");

  const kpiBox3 = new sap.m.VBox({
    items: [
      new sap.m.ObjectStatus({ title: "Last Action", text: "{/lastAction}", state: "{/lastActionState}" }),
      new sap.m.Text({ text: "Tracks latest endpoint execution" })
    ]
  }).addStyleClass("ewmKpiBox");

  const overviewSection = new sap.m.VBox({
    items: [
      new sap.m.Title({ text: "Overview", level: "H4" }).addStyleClass("ewmSectionTitle"),
      new sap.m.Text({ text: "Use this cockpit to validate core EWM flows before automation wiring (n8n/SAP SDK)." }).addStyleClass("ewmSubText"),
      new sap.m.HBox({ wrap: "Wrap", items: [kpiBox1, kpiBox2, kpiBox3] })
    ]
  });

  const materialInput = new sap.m.Input({ value: "MAT-1000", placeholder: "Material ID" });
  const stockPanel = new sap.m.Panel({
    headerText: "Section A | Stock Visibility",
    content: [
      new sap.ui.layout.form.SimpleForm({
        editable: true,
        layout: "ResponsiveGridLayout",
        content: [
          new sap.m.Label({ text: "Material ID" }),
          materialInput
        ]
      }),
      new sap.m.HBox({
        wrap: "Wrap",
        items: [
          new sap.m.Button({
            text: "Run Stock Check",
            icon: "sap-icon://inventory",
            type: "Emphasized",
            press: async function () {
              try {
                const data = await callPost("/api/ewm/stock-check", { materialId: materialInput.getValue() });
                printResult("Stock Check Success", data, "Success");
              } catch (err) {
                printResult("Stock Check Error", err.message, "Error");
              }
            }
          }),
          new sap.m.Button({
            text: "Endpoint",
            type: "Transparent",
            enabled: false
          }).addStyleClass("sapUiTinyMarginBegin")
        ]
      }),
      new sap.m.Text({ text: "POST /api/ewm/stock-check" })
    ]
  }).addStyleClass("ewmCardPanel");

  const taskIdInput = new sap.m.Input({ value: "1", type: "Number", placeholder: "Task ID" });
  const robotForTaskInput = new sap.m.Input({ value: "RB-01", placeholder: "Robot ID" });
  const taskPanel = new sap.m.Panel({
    headerText: "Section B | Task Lifecycle Update",
    content: [
      new sap.ui.layout.form.SimpleForm({
        editable: true,
        layout: "ResponsiveGridLayout",
        content: [
          new sap.m.Label({ text: "Task ID" }),
          taskIdInput,
          new sap.m.Label({ text: "Robot ID" }),
          robotForTaskInput
        ]
      }),
      new sap.m.Button({
        text: "Confirm Task Completion",
        icon: "sap-icon://task",
        type: "Accept",
        press: async function () {
          try {
            const data = await callPost("/api/ewm/task-update", {
              taskId: Number(taskIdInput.getValue()),
              robotId: robotForTaskInput.getValue()
            });
            printResult("Task Update Success", data, "Success");
          } catch (err) {
            printResult("Task Update Error", err.message, "Error");
          }
        }
      }),
      new sap.m.Text({ text: "POST /api/ewm/task-update" })
    ]
  }).addStyleClass("ewmCardPanel");

  const robotExcInput = new sap.m.Input({ value: "RB-01", placeholder: "Robot ID" });
  const binInput = new sap.m.Input({ value: "BIN-A1-01", placeholder: "Bin Location" });
  const reasonInput = new sap.m.Input({ value: "Physical Blockage", placeholder: "Exception Reason" });
  const exceptionPanel = new sap.m.Panel({
    headerText: "Section C | Exception Escalation",
    content: [
      new sap.ui.layout.form.SimpleForm({
        editable: true,
        layout: "ResponsiveGridLayout",
        content: [
          new sap.m.Label({ text: "Robot ID" }),
          robotExcInput,
          new sap.m.Label({ text: "Bin Location" }),
          binInput,
          new sap.m.Label({ text: "Reason" }),
          reasonInput
        ]
      }),
      new sap.m.Button({
        text: "Trigger Blockage Exception",
        icon: "sap-icon://error",
        type: "Negative",
        press: async function () {
          try {
            const data = await callPost("/api/ewm/exception", {
              robotId: robotExcInput.getValue(),
              binLocation: binInput.getValue(),
              reason: reasonInput.getValue()
            });
            printResult("Exception API Response", data, "Information");
          } catch (err) {
            printResult("Exception Triggered (Expected)", err.message, "Warning");
          }
        }
      }),
      new sap.m.Text({ text: "POST /api/ewm/exception" })
    ]
  }).addStyleClass("ewmCardPanel");

  const operationSection = new sap.m.VBox({
    items: [
      new sap.m.Title({ text: "Operation Sections", level: "H4" }).addStyleClass("ewmSectionTitle"),
      stockPanel,
      taskPanel,
      exceptionPanel
    ]
  });

  const quickLinks = new sap.m.OverflowToolbar({
    content: [
      new sap.m.Title({ text: "Quick Access", level: "H5" }),
      new sap.m.ToolbarSpacer(),
      new sap.m.Button({
        text: "Open API Home",
        icon: "sap-icon://navigation-right-arrow",
        press: function () { window.open(baseUrl + "/api/ewm", "_blank"); }
      }),
      new sap.m.Button({
        text: "Open H2 Console",
        icon: "sap-icon://database",
        press: function () { window.open(baseUrl + "/h2-console", "_blank"); }
      }),
      new sap.m.Button({
        text: "Open Landing",
        icon: "sap-icon://home",
        press: function () { window.open(baseUrl + "/index.html", "_blank"); }
      })
    ]
  });

  const responseSection = new sap.m.VBox({
    items: [
      new sap.m.Title({ text: "Response Console", level: "H4" }).addStyleClass("ewmSectionTitle"),
      new sap.m.ObjectStatus({
        title: "Last Execution",
        text: "{/lastAction}",
        state: "{/lastActionState}"
      }),
      resultArea
    ]
  });

  const content = new sap.m.VBox({
    items: [
      statusStrip,
      quickLinks,
      overviewSection,
      operationSection,
      responseSection
    ]
  }).addStyleClass("sapUiContentPadding ewmShell");

  const page = new sap.m.Page({
    customHeader: shellHeader,
    content: [content]
  });

  page.setModel(model);
  app.addPage(page);
  app.placeAt("content");
  connectRealtimeStream();
});
