package org.external.storage.dataholder.user;

import com.fmi.myfitnesspal.user.User;
import com.fmi.myfitnesspal.user.UserName;
import com.fmi.myfitnesspal.user.UserPassword;
import com.fmi.myfitnesspal.user.country.Country;
import com.fmi.myfitnesspal.user.goal.DailyCalorieGoal;
import com.fmi.myfitnesspal.user.sex.Sex;
import com.fmi.myfitnesspal.user.height.Height;
import com.fmi.myfitnesspal.user.height.LengthMeasurementUnit;
import com.fmi.myfitnesspal.user.weight.Weight;
import com.fmi.myfitnesspal.user.weight.WeightMeasurementUnit;

import java.util.Optional;

public record UserJsonFormat(
        String username,
        int hashPassword,
        int heightValue,
        LengthMeasurementUnit heightUnit,
        int weightValue,
        WeightMeasurementUnit weightUnit,
        int age,
        Sex sex,
        Country country,
        int dailyCalorieGoal
) {

    public User toDomain() {
        UserName domainUserName = new UserName(this.username);
        UserPassword domainPassword = new UserPassword(this.hashPassword);
        Height domainHeight = new Height(this.heightValue, this.heightUnit);
        Weight domainWeight = new Weight(this.weightValue, this.weightUnit);
        DailyCalorieGoal domainCalorieGoal = new DailyCalorieGoal(this.dailyCalorieGoal);

        User.UserBuilder builder = User.builder(domainUserName, domainPassword,
                        domainHeight, domainWeight, this.age, this.sex)
                .setCountry(Optional.ofNullable(this.country))
                .setDailyCalorieGoal(Optional.of(domainCalorieGoal));

        return builder.build();
    }

    public static UserJsonFormat toJson(User user) {
        return new UserJsonFormat(
                user.getUserName().userName(),
                user.getPassword().hashPassword(),
                user.getHeight().value(),
                user.getHeight().measure(),
                user.getWeight().value(),
                user.getWeight().measure(),
                user.getAge(),
                user.getSex(),
                user.getCountry().orElse(null),
                user.getDailyCalorieGoal().get().dailyCalories()
        );
    }
}
