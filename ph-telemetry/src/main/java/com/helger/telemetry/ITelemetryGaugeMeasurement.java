/*
 * Copyright (C) 2026 Philip Helger (www.helger.com)
 * philip[at]helger[dot]com
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *         http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.helger.telemetry;

import org.jspecify.annotations.NonNull;

/**
 * The recorder handed to the callback of a gauge created via
 * {@link TelemetryMetrics#gaugeWithCallback(String, String, String, java.util.function.Consumer)}.
 * Each time the backend observes the gauge, the callback records one value per attribute set -
 * e.g. the size of a registry split by the source of its entries.
 * <p>
 * An instance is only valid for the duration of the callback invocation it was passed to. Do not
 * keep a reference to it.
 *
 * @author Philip Helger
 * @since 1.1.3
 */
@FunctionalInterface
public interface ITelemetryGaugeMeasurement
{
  /**
   * Record a value with no attached attributes.
   *
   * @param nValue
   *        The observed value.
   */
  default void record (final long nValue)
  {
    record (nValue, TelemetryAttributes.EMPTY);
  }

  /**
   * Record a value with the given attributes. Record each distinct attribute set at most once per
   * callback invocation.
   *
   * @param nValue
   *        The observed value.
   * @param aAttributes
   *        The attributes to associate with this value. Never <code>null</code>; pass
   *        {@link TelemetryAttributes#EMPTY} explicitly when no dimensions are needed.
   */
  void record (long nValue, @NonNull TelemetryAttributes aAttributes);
}
