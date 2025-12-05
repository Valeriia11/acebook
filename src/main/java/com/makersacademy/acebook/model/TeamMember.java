package com.makersacademy.acebook.model;



    public class TeamMember {
        private String name;
        private String role;
        private String photoUrl;
        private String description;

        public TeamMember(String name, String role, String photoUrl, String description) {
            this.name = name;
            this.role = role;
            this.photoUrl = photoUrl;
            this.description = description;
        }

        public String getName() {
            return name; }
        public String getRole() {
            return role; }
        public String getPhotoUrl() {
            return photoUrl; }
        public String getDescription() {
            return description; }
    }

