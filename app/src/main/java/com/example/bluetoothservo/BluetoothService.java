package com.example.bluetoothservo;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.util.Log;

import java.io.IOException;
import java.io.OutputStream;
import java.util.UUID;

public class BluetoothService {

    private static BluetoothSocket bluetoothSocket;
    private static OutputStream outputStream;
    private static final String TAG = "BluetoothService";

    // Replace with your actual Bluetooth MAC address
    private static final String DEVICE_MAC_ADDRESS = "98:DA:50:03:59:19";

    // UUID for SPP (Serial Port Profile)
    private static final UUID PORT_UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");

    private static boolean keepAliveRunning = false;

    // Connect in a background thread
    public static void connect() {
        new Thread(() -> {
            BluetoothAdapter bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();

            if (bluetoothAdapter == null || !bluetoothAdapter.isEnabled()) {
                Log.e(TAG, "Bluetooth not available or not enabled");
                return;
            }

            bluetoothAdapter.cancelDiscovery(); // Very important before connecting

            BluetoothDevice device;
            try {
                device = bluetoothAdapter.getRemoteDevice(DEVICE_MAC_ADDRESS);
            } catch (IllegalArgumentException e) {
                Log.e(TAG, "Invalid MAC address", e);
                return;
            }

            try {
                BluetoothSocket socket = device.createRfcommSocketToServiceRecord(PORT_UUID);
                socket.connect();
                setSocket(socket);
                Log.d(TAG, "Connected successfully to device.");
            } catch (IOException e) {
                Log.e(TAG, "Connection failed", e);
                closeSocket(); // Ensure cleanup
            }
        }).start();
    }

    // Assign socket and initialize stream
    public static synchronized void setSocket(BluetoothSocket socket) {
        closeSocket(); // Always clean up previous connections
        bluetoothSocket = socket;
        try {
            if (bluetoothSocket != null && bluetoothSocket.isConnected()) {
                outputStream = bluetoothSocket.getOutputStream();
                Log.d(TAG, "Bluetooth connected, output stream initialized.");
            } else {
                Log.e(TAG, "Socket is null or not connected");
            }
        } catch (IOException e) {
            Log.e(TAG, "Error initializing output stream", e);
        }
    }

    // Check connection status
    public static boolean isConnected() {
        boolean connected = bluetoothSocket != null && bluetoothSocket.isConnected();
        Log.d(TAG, "Bluetooth connection status: " + connected);
        return connected;
    }

    // Send data to device
    public static boolean sendData(String data) {
        if (!isConnected() || outputStream == null) {
            Log.e(TAG, "Cannot send data: Not connected or output stream is null.");
            reconnectBluetooth(); // Optional retry
            return false;
        }

        try {
            outputStream.write(data.getBytes());
            outputStream.flush();
            Log.d(TAG, "Sent data: " + data);
            return true;
        } catch (IOException e) {
            Log.e(TAG, "Error sending data", e);
            closeSocket();
            reconnectBluetooth(); // Try again
            return false;
        }
    }

    // Reconnect with same settings
    public static void reconnectBluetooth() {
        Log.d(TAG, "Attempting to reconnect...");
        connect(); // Reuse connect method
    }

    // Close existing connection
    public static void closeSocket() {
        if (outputStream != null) {
            try {
                outputStream.close();
                Log.d(TAG, "Output stream closed.");
            } catch (IOException e) {
                Log.e(TAG, "Error closing output stream", e);
            }
            outputStream = null;
        }

        if (bluetoothSocket != null) {
            try {
                bluetoothSocket.close();
                Log.d(TAG, "Bluetooth socket closed.");
            } catch (IOException e) {
                Log.e(TAG, "Error closing Bluetooth socket", e);
            }
            bluetoothSocket = null;
        }
    }

    // Keep connection alive by checking every 5 seconds
    public static void startConnectionKeepAlive() {
        keepAliveRunning = true;
        new Thread(() -> {
            while (keepAliveRunning) {
                if (!isConnected()) {
                    reconnectBluetooth();
                }
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException e) {
                    Log.e(TAG, "Keep-alive thread interrupted", e);
                }
            }
        }).start();
    }

    // Stop keep-alive loop
    public static void stopConnectionKeepAlive() {
        keepAliveRunning = false;
    }
}
