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
package com.helger.telemetry.jfr;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.helger.annotation.concurrent.ThreadSafe;
import com.helger.telemetry.ITelemetryGauge;
import com.helger.telemetry.ITelemetryGaugeMeasurement;

/**
 * {@link ITelemetryGauge} whose callback is invoked by the periodic hook of
 * {@link JfrTelemetryMeterSPI}. Every value the callback records is emitted as one
 * {@code com.helger.telemetry.Gauge} JFR event. {@link #close()} unregisters the gauge from the
 * meter, after which the callback is no longer invoked.
 *
 * @author Philip Helger
 */
@ThreadSafe
final class JfrTelemetryGauge implements ITelemetryGauge
{
  private final JfrTelemetryMeterSPI m_aMeter;
  private final String m_sName;
  private final String m_sUnit;
  private final Consumer <ITelemetryGaugeMeasurement> m_aCallback;
  private final AtomicBoolean m_aClosed = new AtomicBoolean (false);

  JfrTelemetryGauge (@NonNull final JfrTelemetryMeterSPI aMeter,
                     @NonNull final String sName,
                     @Nullable final String sUnit,
                     @NonNull final Consumer <ITelemetryGaugeMeasurement> aCallback)
  {
    m_aMeter = aMeter;
    m_sName = sName;
    m_sUnit = sUnit;
    m_aCallback = aCallback;
  }

  void commitSnapshot ()
  {
    if (!m_aClosed.get ())
      m_aCallback.accept ( (nValue, aAttributes) -> {
        final JfrGaugeEvent aEvent = new JfrGaugeEvent ();
        aEvent.m_sName = m_sName;
        aEvent.m_sUnit = m_sUnit;
        aEvent.m_sAttributes = JfrAttributesConverter.toFlatString (aAttributes);
        aEvent.m_nValue = nValue;
        aEvent.commit ();
      });
  }

  public void close ()
  {
    if (m_aClosed.compareAndSet (false, true))
      m_aMeter.removeGauge (this);
  }
}
