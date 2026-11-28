package com.yasinkanli.microservice.dddecommerce.shared.domain;

public abstract class Entity<ID> {

  private final ID id;

  protected Entity(ID id) {
    this.id = Assert.notNull(id, "Kimlik");
  }

  public ID id() {
    return id;
  }

  @Override
  public boolean equals(Object other) {
    if (this == other) {
      return true;
    }
    if (other == null || getClass() != other.getClass()) {
      return false;
    }
    return id.equals(((Entity<?>) other).id);
  }

  @Override
  public int hashCode() {
    return id.hashCode();
  }
}
