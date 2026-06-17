package cn.xuemz.utils;

import jakarta.servlet.http.HttpServletRequest;

/**
 * 客户端 IP 解析工具类。
 * 适用于应用部署在 Nginx、网关等反向代理之后的场景，
 * 按优先级从常见代理请求头中解析真实 IP，均无效时回退至 {@link HttpServletRequest#getRemoteAddr()}。
 *
 * @author xue_mz
 */
public final class IpUtils {

    /**
     * 代理 IP 请求头，按优先级从高到低排列
     */
    private static final String[] HEADERS = {"X-Forwarded-For", "X-Real-IP", "Proxy-Client-IP"};

    private IpUtils() {
    }

    /**
     * 获取客户端真实 IP 地址
     *
     * @param request 当前 HTTP 请求
     * @return 解析到的 IP；request 为 null 或无法解析时返回 null
     */
    public static String getRealityIp(HttpServletRequest request) {
        if (request == null) {
            return null;
        }
        for (String header : HEADERS) {
            String ip = parseHeaderIp(request.getHeader(header));
            if (ip != null) {
                return ip;
            }
        }
        String remoteAddr = request.getRemoteAddr();
        return remoteAddr == null ? null : remoteAddr.trim();
    }

    /**
     * 从单个请求头中解析有效 IP
     * X-Forwarded-For 可能包含多级代理 IP（逗号分隔），取第一个有效值；
     * 若首段为 127.0.0.1 且存在后续 IP，则跳过（常见于 Nginx 本机转发）。
     *
     * @param header 请求头原始值
     * @return 有效 IP，无法解析时返回 null
     */
    private static String parseHeaderIp(String header) {
        if (header == null || header.trim().isEmpty() || "unknown".equalsIgnoreCase(header.trim())) {
            return null;
        }
        String[] ips = header.split(",");
        for (String ip : ips) {
            ip = ip.trim();
            if (ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
                continue;
            }
            // Nginx 本机转发时首段常为 127.0.0.1，取后续真实 IP
            if ("127.0.0.1".equals(ip) && ips.length > 1) {
                continue;
            }
            return ip;
        }
        return null;
    }

}
