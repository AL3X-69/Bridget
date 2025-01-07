package dev.alex6.bridget.notion.entities;

public class User extends NotionEntity {
    private String id;
    private UserType type;
    private String name;
    private String avatarUrl;
    private Person person;
    private Bot bot;

    public enum UserType {
        PERSON,
        BOT
    }

    public static class Person {
        private String email;

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }
    }

    public static class Bot {
        private Owner owner;
        private String workspaceName;

        public Owner getOwner() {
            return owner;
        }

        public void setOwner(Owner owner) {
            this.owner = owner;
        }

        public String getWorkspaceName() {
            return workspaceName;
        }

        public void setWorkspaceName(String workspaceName) {
            this.workspaceName = workspaceName;
        }
    }

    public static class Owner extends TypedObject {}
}
