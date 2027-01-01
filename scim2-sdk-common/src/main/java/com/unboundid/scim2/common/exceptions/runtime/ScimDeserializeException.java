/*
 * Copyright 2026-2027 Ping Identity Corporation
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
/*
 * Copyright 2026-2027 Ping Identity Corporation
 *
 * This program is free software; you can redistribute it and/or modify
 * it under the terms of the GNU General Public License (GPLv2 only)
 * or the terms of the GNU Lesser General Public License (LGPLv2.1 only)
 * as published by the Free Software Foundation.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program; if not, see <http://www.gnu.org/licenses>.
 */

package com.unboundid.scim2.common.exceptions.runtime;


import com.unboundid.scim2.common.annotations.NotNull;
import tools.jackson.core.JacksonException;

import java.io.Serial;

/**
 * This exception class is used when the SCIM SDK encounters a failure to
 * deserialize JSON data into an object. It is generally thrown from custom
 * deserializer implementations in the SCIM SDK (e.g.,
 * {@link com.unboundid.scim2.common.utils.StatusDeserializer}), and is
 * typically caused by malformed JSON data.
 *
 * @since 6.0.0
 */
public class ScimDeserializeException extends JacksonException
{
  @Serial
  private static final long serialVersionUID = -7335351834824793369L;

  /**
   * Constructs a new exception indicating a failure to deserialize SCIM
   * resource data.
   *
   * @param message   The error message for this deserialization failure.
   */
  public ScimDeserializeException(@NotNull final String message)
  {
    super(message);
  }

  /**
   * Constructs a new exception indicating a failure to deserialize SCIM
   * resource data.
   *
   * @param message The error message for this deserialization failure.
   * @param cause   The exception that caused the failure.
   */
  public ScimDeserializeException(@NotNull final String message,
                                  @NotNull final Throwable cause)
  {
    super(message, cause);
  }
}
