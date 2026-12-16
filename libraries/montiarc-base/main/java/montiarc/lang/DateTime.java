/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Adapts Java's {@link LocalDateTime} for use in MontiArc models.
 *
 * <p>The adapted value is immutable. Consequently, a {@code DateTime} returned by
 * {@link Simulation#getCurrentDateTime()} is a snapshot of the simulation time.</p>
 */
public class DateTime extends DateTimeTOP {

  protected final LocalDateTime adaptee;

  public DateTime(LocalDateTime adaptee) {
    this.adaptee = Objects.requireNonNull(adaptee);
  }

  protected LocalDateTime getAdaptee() {
    return adaptee;
  }

  @Override
  public int getYear() {
    return getAdaptee().getYear();
  }

  @Override
  public int getMonth() {
    return getAdaptee().getMonthValue();
  }

  @Override
  public int getDayOfMonth() {
    return getAdaptee().getDayOfMonth();
  }

  @Override
  public int getHour() {
    return getAdaptee().getHour();
  }

  @Override
  public int getMinute() {
    return getAdaptee().getMinute();
  }

  @Override
  public int getSecond() {
    return getAdaptee().getSecond();
  }

  @Override
  public int getNanosecond() {
    return getAdaptee().getNano();
  }

  @Override
  public boolean equals(Object other) {
    return other instanceof DateTime && getAdaptee().equals(((DateTime) other).getAdaptee());
  }

  @Override
  public int hashCode() {
    return getAdaptee().hashCode();
  }

  @Override
  public String toString() {
    return getAdaptee().toString();
  }
}
