package com.coursework.smartcampus.store;

import com.coursework.smartcampus.model.Room;
import com.coursework.smartcampus.model.Sensor;
import com.coursework.smartcampus.model.SensorReading;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class CampusMemoryStore {
    public static final Map<String, Room> ROOMS = new ConcurrentHashMap<String, Room>();
    public static final Map<String, Sensor> SENSORS = new ConcurrentHashMap<String, Sensor>();
    public static final Map<String, List<SensorReading>> SENSOR_HISTORY = new ConcurrentHashMap<String, List<SensorReading>>();

    static {
        Room library = new Room("LIB-301", "Library Quiet Study", 50);
        Room lab = new Room("LAB-101", "Programming Lab", 35);
        ROOMS.put(library.getId(), library);
        ROOMS.put(lab.getId(), lab);

        Sensor s1 = new Sensor("CO2-001", "CO2", "ACTIVE", 410.0, "LIB-301");
        Sensor s2 = new Sensor("TEMP-002", "Temperature", "MAINTENANCE", 23.0, "LAB-101");
        SENSORS.put(s1.getId(), s1);
        SENSORS.put(s2.getId(), s2);
        library.getSensorIds().add(s1.getId());
        lab.getSensorIds().add(s2.getId());

        readingsFor("CO2-001").add(new SensorReading(java.util.UUID.randomUUID().toString(), System.currentTimeMillis(), 405.0));
        readingsFor("CO2-001").add(new SensorReading(java.util.UUID.randomUUID().toString(), System.currentTimeMillis(), 410.0));
    }

    private CampusMemoryStore() {}

    public static List<SensorReading> readingsFor(String sensorId) {
        return SENSOR_HISTORY.computeIfAbsent(sensorId, k -> Collections.synchronizedList(new ArrayList<SensorReading>()));
    }
}
