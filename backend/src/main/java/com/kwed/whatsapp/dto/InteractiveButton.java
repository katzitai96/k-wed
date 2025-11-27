package com.kwed.whatsapp.dto;

public class InteractiveButton {
    private String type = "reply";
    private Reply reply;

    public InteractiveButton() {
    }

    public InteractiveButton(String id, String title) {
        this.reply = new Reply(id, title);
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Reply getReply() {
        return reply;
    }

    public void setReply(Reply reply) {
        this.reply = reply;
    }

    public static class Reply {
        private String id;
        private String title;

        public Reply() {
        }

        public Reply(String id, String title) {
            this.id = id;
            this.title = title;
        }

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }
    }
}

