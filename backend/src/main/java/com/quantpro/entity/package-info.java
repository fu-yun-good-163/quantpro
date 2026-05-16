/**
 * JPA 实体：与 {@code init.sql} 中表结构对应；JSON 列通过 {@code @Type(type = "json")} 映射为集合等类型。
 */
@org.hibernate.annotations.TypeDef(name = "json", typeClass = com.vladmihalcea.hibernate.type.json.JsonType.class)
package com.quantpro.entity;
