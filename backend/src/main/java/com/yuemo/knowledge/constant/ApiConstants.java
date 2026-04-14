package com.yuemo.knowledge.constant;

public class ApiConstants {

    private static final String GATEWAY_PREFIX = "/api";

    public static final String USER = GATEWAY_PREFIX + "/user";
    public static final String USER_SEND_CODE = "/send-code";
    public static final String USER_CHECK_USERNAME = "/check-username";
    public static final String USER_CHECK_EMAIL = "/check-email";
    public static final String USER_REGISTER = "/register";
    public static final String USER_LOGIN = "/login";
    public static final String USER_SEND_RESET_CODE = "/send-reset-code";
    public static final String USER_RESET_PASSWORD = "/reset-password";
    public static final String USER_CHANGE_PASSWORD = "/change-password";

    public static final String NODE = GATEWAY_PREFIX + "/node";
    public static final String NODE_ADD = "";
    public static final String NODE_UPDATE = "/{id}";
    public static final String NODE_DELETE = "/{id}";
    public static final String NODE_ADD_PARENT = "/{id}/add-parent";
    public static final String NODE_GET_NODES = "/nodes";
    public static final String NODE_CLEAR_CACHE = "/clear-cache";

    public static final String NODE_CONTENT = GATEWAY_PREFIX + "/node-content";
    public static final String NODE_CONTENT_GET = "/{nodeId}";
    public static final String NODE_CONTENT_UPLOAD_IMAGE = "/upload-image";
    public static final String NODE_CONTENT_UPLOAD_VIDEO = "/upload-video";
    public static final String NODE_CONTENT_SAVE = "/{nodeId}";
    public static final String NODE_CONTENT_DELETE = "/{nodeId}";

    public static final String AI = GATEWAY_PREFIX + "/ai";
    public static final String AI_ASK = "/ask";
    public static final String AI_ADD_DOCUMENT = "/add-document";

}
