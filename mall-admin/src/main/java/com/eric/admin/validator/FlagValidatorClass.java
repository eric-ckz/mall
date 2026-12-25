package com.eric.admin.validator;

import cn.hutool.core.util.ArrayUtil;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * 状态标记校验器
 */
public class FlagValidatorClass implements ConstraintValidator<FlagValidator,Integer> {
    private String[] values;
    @Override
    public void initialize(FlagValidator flagValidator) {
        this.values = flagValidator.value();
    }

    @Override
    public boolean isValid(Integer value, ConstraintValidatorContext constraintValidatorContext) {
        boolean isValid = false;
        if(value==null){
            //当状态为空时使用默认值
            return true;
        }
        return ArrayUtil.contains(values, value.toString());

        //todo check ArrayUtil.contains(values, value)是否跟for循环的作用一致
        //for (String val : values) {
        //    if (val.equals(String.valueOf(value))) {
        //        isValid = true;
        //        break;
        //    }
        //}
        //return isValid;
    }
}
