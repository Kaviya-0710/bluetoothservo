package com.example.bluetoothservo;

public class BluetoothSingleton {
    private static BluetoothSingleton instance;
    private BluetoothService bluetoothService;

    private BluetoothSingleton() {}

    public static BluetoothSingleton getInstance() {
        if (instance == null) {
            instance = new BluetoothSingleton();
        }
        return instance;
    }

    public void setBluetoothService(BluetoothService service) {
        this.bluetoothService = service;
    }

    public BluetoothService getBluetoothService() {
        return bluetoothService;
    }
}
