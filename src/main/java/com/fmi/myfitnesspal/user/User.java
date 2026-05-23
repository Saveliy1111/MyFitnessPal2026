package com.fmi.myfitnesspal.user;

import com.fmi.myfitnesspal.user.activitylevel.ActivityLevel;
import com.fmi.myfitnesspal.user.country.Country;
import com.fmi.myfitnesspal.user.sex.Sex;
import com.fmi.myfitnesspal.user.height.Height;
import com.fmi.myfitnesspal.user.weight.Weight;

import java.util.Objects;
import java.util.Optional;

public final class User {

    private final UserName userName;
    private final UserPassword password;

    private final Height height;
    private final Weight weight;
    private final int age;
    private final Sex sex;

    private final Optional<Country> country;
    private final Optional<ActivityLevel> activityLevel;
    private final Optional<Integer> dailyCalorieGoal;

    public UserName getUserName() {
        return this.userName;
    }

    public UserPassword getPassword() {
        return this.password;
    }

    public Height getHeight() {
        return this.height;
    }

    public Weight getWeight() {
        return this.weight;
    }

    public int getAge() {
        return this.age;
    }

    public Sex getSex() {
        return this.sex;
    }

    public Optional<Country> getCountry() {
        return this.country;
    }

    public Optional<ActivityLevel> getActivityLevel() {
        return this.activityLevel;
    }

    public Optional<Integer> getDailyCalorieGoal() {
        return this.dailyCalorieGoal;
    }

    public static UserBuilder builder(UserName userName, UserPassword password,
                                      Height height, Weight weight, int age, Sex sex) {
        return new UserBuilder(userName, password, height, weight, age, sex);
    }

    public UserBuilder toBuilder() {
        return new UserBuilder(this.userName, this.password, this.height, this.weight, this.age, this.sex)
                .setCountry(this.country)
                .setActivityLevel(this.activityLevel)
                .setDailyCalorieGoal(this.dailyCalorieGoal);
    }

    private User(UserBuilder builder) {
        this.userName = builder.userName;
        this.password = builder.password;
        this.height = builder.height;
        this.weight = builder.weight;
        this.age = builder.age;
        this.sex = builder.sex;
        this.country = builder.country;
        this.activityLevel = builder.activityLevel;
        this.dailyCalorieGoal = builder.dailyCalorieGoal;
    }

    public static final class UserBuilder {
        private final UserName userName;
        private UserPassword password;
        private final Height height;
        private final Weight weight;
        private final int age;
        private final Sex sex;

        private Optional<Country> country = Optional.empty();
        private Optional<ActivityLevel> activityLevel = Optional.empty();
        private Optional<Integer> dailyCalorieGoal = Optional.empty();

        private UserBuilder(UserName userName, UserPassword password, Height height, Weight weight, int age, Sex sex) {
            this.userName = Objects.requireNonNull(userName, "UserName cannot be null");
            this.password = Objects.requireNonNull(password, "Password cannot be null");
            this.height = Objects.requireNonNull(height, "Height cannot be null");
            this.weight = Objects.requireNonNull(weight, "Weight cannot be null");
            this.sex = Objects.requireNonNull(sex, "Sex cannot be null");

            if (age <= 0) {
                throw new IllegalArgumentException("Age must be positive");
            }
            this.age = age;
        }

        public UserBuilder setPassword(UserPassword password) {
            this.password = Objects.requireNonNull(password, "Password cannot be null");
            return this;
        }

        public UserBuilder setCountry(Optional<Country> country) {
            this.country = country;
            return this;
        }

        public UserBuilder setActivityLevel(Optional<ActivityLevel> activityLevel) {
            this.activityLevel = activityLevel;
            return this;
        }

        public UserBuilder setDailyCalorieGoal(Optional<Integer> dailyCalorieGoal) {
            this.dailyCalorieGoal = dailyCalorieGoal;
            return this;
        }

        public User build() {
            return new User(this);
        }
    }
}
