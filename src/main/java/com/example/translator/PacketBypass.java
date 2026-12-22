package com.example.translator;

import net.minecraft.client.Minecraft;
import net.minecraft.network.packet.Packet;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

public class PacketBypass {
    public static void sendDirect(Packet<?> packet) {
        try {
            Object nh = Minecraft.getInstance().getNetworkHandler();
            if (nh == null) return;
            for (Field f : nh.getClass().getDeclaredFields()) {
                f.setAccessible(true);
                Object val = f.get(nh);
                if (val == null) continue;
                for (Method m : val.getClass().getMethods()) {
                    if (m.getParameterCount() == 1 && m.getParameterTypes()[0] == Packet.class) {
                        m.invoke(val, packet);
                        return;
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
