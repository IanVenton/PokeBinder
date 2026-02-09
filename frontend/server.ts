// server.ts
import express from 'express';
import cors from 'cors';
import path from 'path';

const app = express();
const PORT = 5174; // your frontend port

app.use(cors({
    origin: 'http://localhost:5173', // allow Vite dev client
    credentials: true
}));


app.use(express.static(path.join(__dirname, 'dist')));

// Example fallback for SPA routing
app.get('*', (_req, res) => {
    res.sendFile(path.join(__dirname, 'dist', 'index.html'));
});

app.listen(PORT, () => {
    console.log(`Frontend server running at http://localhost:${PORT}`);
});
