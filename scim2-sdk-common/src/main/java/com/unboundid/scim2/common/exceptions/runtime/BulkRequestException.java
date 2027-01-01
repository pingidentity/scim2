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
import com.unboundid.scim2.common.annotations.Nullable;
import com.unboundid.scim2.common.bulk.BulkRequest;
import com.unboundid.scim2.common.exceptions.BadRequestException;

import java.io.Serial;


/**
 * This class represents a SCIM exception pertaining to an invalid state for
 * bulk requests. This exception indicates that client-provided data in a bulk
 * request would have resulted in an invalid object, and is most likely to occur
 * when deserializing a bulk request JSON into a {@link BulkRequest}. This
 * exception type should generally be caught and re-thrown as a
 * {@link BadRequestException} to indicate invalid data from a client request.
 * <br><br>
 *
 * This is defined as a runtime exception to avoid unnecessary try-catch blocks
 * for situations that are expected to be uncommon edge cases. This custom
 * exception type is defined so that applications may easily catch these
 * specific errors, such as in a Spring controller advice.
 *
 * @see BulkResponseException
 */
public class BulkRequestException extends RuntimeException
{
  @Serial
  private static final long serialVersionUID = -3269213834837860776L;

  /**
   * Constructs a bulk request exception.
   *
   * @param message  The error message for this SCIM bulk exception.
   */
  public BulkRequestException(@NotNull final String message)
  {
    super(message);
  }

  /**
   * Constructs a bulk request exception.
   *
   * @param message  The error message for this SCIM bulk exception.
   * @param cause    The cause (which is saved for later retrieval by the
   *                 {@link #getCause()} method). A {@code null} value is
   *                 permitted, and indicates that the cause is nonexistent or
   *                 unknown.
   */
  public BulkRequestException(@NotNull final String message,
                              @Nullable final Throwable cause)
  {
    super(message, cause);
  }
}
