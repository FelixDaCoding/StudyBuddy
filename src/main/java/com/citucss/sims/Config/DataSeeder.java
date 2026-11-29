package com.citucss.sims.Config;

import com.citucss.sims.Entity.Course;
import com.citucss.sims.Entity.User;
import com.citucss.sims.Repository.CourseRepository;
import com.citucss.sims.Repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/** Fills an empty database with an admin, a few students and the starting course list. */
@Component
public class DataSeeder implements CommandLineRunner {
    private final UserRepository users;
    private final CourseRepository courses;

    public DataSeeder(UserRepository users, CourseRepository courses) {
        this.users = users;
        this.courses = courses;
    }

    @Override
    public void run(String... args) {
        if (courses.count() == 0) {
            course("IT317", "Project Management for IT");
            course("CSIT321", "Application Development");
            course("IT342", "Systems Integration and Architecture");
            course("CSIT327", "Information Management 2");
            course("GE-MMW", "Mathematics in the Modern World");
        }
        if (users.count() == 0) {
            user("Platform Admin", "admin@cit.edu", "admin", null, null, null);
            user("Alex Rivera", "alex.rivera@cit.edu", "student", "Group discussion", "Mon-AM,Wed-PM,Fri-PM", "IT317,CSIT321");
            user("Maya Santos", "maya.santos@cit.edu", "student", "Group discussion", "Mon-AM,Wed-PM,Thu-PM", "IT317,IT342");
            user("Josh Lim", "josh.lim@cit.edu", "tutor", "One-on-one", "Wed-PM,Fri-PM,Sat-AM", "CSIT321,CSIT327");
            user("Bea Cruz", "bea.cruz@cit.edu", "student", "Quiet co-study", "Tue-AM,Thu-AM", "GE-MMW,IT342");
        }
    }

    private void course(String code, String name) {
        Course c = new Course();
        c.code = code;
        c.name = name;
        courses.save(c);
    }

    private void user(String name, String email, String role, String style, String availability, String subjects) {
        User u = new User();
        u.fullName = name;
        u.email = email;
        u.accountRole = role;
        u.preferredStudyStyle = style;
        u.availabilitySchedule = availability;
        u.subjects = subjects;
        users.save(u);
    }
}
