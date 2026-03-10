package com.mrp;

import com.mrp.http.Router;
import com.mrp.util.Config;

public class MRPServer {
    public static void main(String[] args) {
        try {
            int port = Integer.parseInt(Config.get("server.port", "8080"));
            AppContext ctx = new AppContext();
            Router router = new Router(port, ctx);
            router.start();
            System.out.println("MRP server running on http://localhost:" + port);
        } catch (Throwable e) {
            System.err.println("MRP server failed to start: " + e.getMessage());
            e.printStackTrace(System.err);
            System.exit(1);
        }
    }
}