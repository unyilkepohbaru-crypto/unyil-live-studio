
import express from "express";
import http from "http";
import { Server } from "socket.io";

const app = express();
const server = http.createServer(app);
const io = new Server(server, {
  cors: { origin: "*" }
});

app.use(express.json());
app.use(express.static("public"));

app.get("/api/status", (req, res) => {
  res.json({
    app: "UNYIL LIVE STUDIO",
    status: "online",
    version: "1.0.0"
  });
});

io.on("connection", (socket) => {
  console.log("Perangkat terhubung:", socket.id);

  socket.on("disconnect", () => {
    console.log("Perangkat terputus:", socket.id);
  });
});

const PORT = process.env.PORT || 3000;

server.listen(PORT, "0.0.0.0", () => {
  console.log("UNYIL LIVE STUDIO berjalan di port", PORT);
});
