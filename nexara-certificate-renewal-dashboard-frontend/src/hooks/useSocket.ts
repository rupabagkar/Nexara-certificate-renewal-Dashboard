import { useEffect, useState } from 'react';
import { io, Socket } from 'socket.io-client';

// Vite exposes env vars on import.meta.env (VITE_ prefix); `process` does not
// exist in the browser. Falls back to the page's own origin.
const SOCKET_URL: string = (import.meta.env.VITE_SOCKET_URL as string | undefined) || window.location.origin;

export function useSocket() {
  const [socket, setSocket] = useState<Socket | null>(null);

  useEffect(() => {
    const socketInstance = io(SOCKET_URL);
    setSocket(socketInstance);

    return () => {
      socketInstance.disconnect();
    };
  }, []);

  return socket;
}