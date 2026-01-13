package com.weather.report.test.extended.model;

import jakarta.persistence.Entity;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;

import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class BaseModelTest {

  public boolean isEntity(Class<?> type) {
    return type.isAnnotationPresent(Entity.class);
  }

  public List<Class<?>> findRelations(Class<?> source, Class<?> target) {
    List<Class<?>> result = new ArrayList<>();

    for (Field field : source.getDeclaredFields()) {
      Class<?> fieldTargetType = extractTargetType(field);
      if (fieldTargetType == null) {
        continue;
      }
      if (!fieldTargetType.equals(target)) {
        continue;
      }

      Class<?> kind = resolveRelationshipKind(field);
      if (kind == null) {
        continue;
      }

      result.add(kind);
    }

    return result;
  }

  private Class<?> resolveRelationshipKind(Field field) {
    if (field.isAnnotationPresent(OneToOne.class)) {
      return OneToOne.class;
    }
    if (field.isAnnotationPresent(OneToMany.class)) {
      return OneToMany.class;
    }
    if (field.isAnnotationPresent(ManyToOne.class)) {
      return ManyToOne.class;
    }
    if (field.isAnnotationPresent(ManyToMany.class)) {
      return ManyToMany.class;
    }
    return null;
  }

  private Class<?> extractTargetType(Field field) {
    Class<?> fieldType = field.getType();
    if (Collection.class.isAssignableFrom(fieldType)) {
      Type generic = field.getGenericType();
      if (generic instanceof ParameterizedType pt) {
        Type[] args = pt.getActualTypeArguments();
        if (args.length == 1 && args[0] instanceof Class<?> c) {
          return c;
        }
      }
      return null;
    }
    return fieldType;
  }
}
