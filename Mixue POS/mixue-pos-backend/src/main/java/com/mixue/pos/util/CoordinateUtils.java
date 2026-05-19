package com.mixue.pos.util;

/**
 * 坐标工具类
 */
public class CoordinateUtils {
    
    private static final double EARTH_RADIUS = 6371000; // 地球半径（米）
    
    /**
     * 计算两点间距离（Haversine 公式）
     */
    public static double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                   Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                   Math.sin(dLon / 2) * Math.sin(dLon / 2);
        
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        
        return EARTH_RADIUS * c;
    }
    
    /**
     * 判断坐标是否在范围内
     */
    public static boolean isInRadius(double centerLat, double centerLon, 
                                     double targetLat, double targetLon, 
                                     double radiusMeters) {
        double distance = calculateDistance(centerLat, centerLon, targetLat, targetLon);
        return distance <= radiusMeters;
    }
}
