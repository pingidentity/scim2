# Change Log
All notable changes to this project will be documented in this file.
This project adheres to [Semantic Versioning](https://semver.org/).

## 6.1.1 - TBD
Added a new `Filter.getLeafComponents()` method to simplify filter analysis when dealing with
complicated filter trees. This method returns all subordinate leaf filters in a flat list so that
callers can avoid cases that would require manual filter tree traversal. The filter may not have
more than 1000 layers of nesting by default, which is configurable with the
`com.unboundid.scim2.common.filters.Filter.MAX_TRAVERSAL_DEPTH` system property.

Corrected some filter subclass nullability annotations to allow for null-free analysis such as
`filter instanceof NotFilter notFilter && notFilter.getInvertedFilter().equals(...)`. These were
permissible before, but should no longer indicate nullability warnings for IDEs configured to use
the SCIM SDK's nullability annotations.

Changed behavior when deserializing `EnterpriseUserExtension` JSON objects where the `manager` field
is set to a string instead of an appropriate complex object. The string will be treated as a complex
object of `{ "value": "originalString" }`.

Fixed an issue where the `JacksonExceptionMapper` would print location data when it was unavailable
("at line: -1, column: -1"). As part of this update, the exception message for GenericScimResource
deserialization errors was changed to provide more information (e.g., "Unexpected character").

When creating a remove patch operation with a `value`, paths other than "members" continue to throw
a `BadRequestException`. This exception has been updated to include a `scimType` value of
"invalidSyntax". The exception message was also updated to provide more clarity.

## 6.1.0 - 2026-Oct-15
Added support for [RFC 9944](https://datatracker.ietf.org/doc/html/rfc9944), an update to the SCIM
standard describing device management with SCIM. For an overview on leveraging device management
with the SCIM SDK, see the `DeviceResource` class-level Javadoc. This update includes:
* A new `com.unboundid.scim2.common.types.devices` package that contains model classes for resources
  such as `EndpointAppResource`, as well as extension objects such as `BleDeviceExtension`.
* Updated `AttributeDefinition` with new fields such as `pattern`, as well as the addition of
  `MANUFACTURER` and `ENTERPRISE` uniqueness constants.

Fixed an issue with deserializing a GenericScimResource object when it was embedded within a list
response.

Updated Jackson from 3.1.3 to 3.2.3 and jackson-annotations from 2.21 to 2.22.

Fixed an issue where GenericScimResource would use case-sensitive property names if the resource was
initialized with an ObjectNode that was not a SCIM SDK `CaseIgnoreObjectNode`.

Updated the handling of bulk patch operations to reflect the information shown in RFC 7644's
[errata](https://errata.rfc-editor.org/eid5050/). Now, `BulkOperation` objects with a "PATCH" method
will always contain the `data.schemas` subfield, reflecting that the `data` is a `PatchRequest`.
Previously, this subfield was not printed. When a bulk patch JSON is converted to an object, the
`schemas` subfield is not required to be present in the source JSON. However, it will be added if it
was missing, ensuring that a `PatchRequest` is always available at runtime when `getData()` and
`getDataAsScimResource()` are called. See the `BulkOperation.java` Javadoc for more information.

Corrected an annotation in `PatchRequest` which did not mark `Operations` with a multiValueClass.

Fixed an issue where Jackson `JsonReadFeature` properties were not used despite the property being
set on the MapperFactory.

Fixed `hashCode()` implementations in `Session.java` and `ExternalIdentity.java` which previously
did not include the values of `id` and `meta`.

Updated `AttributeDefinition.java` to use default values for missing definitions as dictated by
RFC 7643. For example, if `uniqueness` is missing from a JSON object, the AttributeDefinition
will use `Uniqueness.NONE`. This class's documentation was also updated to provide better details.

Updated `AttributeDefinition.toString()` to print a JSON model of the object to be consistent with
all other SCIM objects in the library.

Updated `DateTimeUtils.parse()` to support date strings without timestamps (e.g., "1970-01-01").
The time values will always be set to the start of the day.

Updated the `@Attribute` annotation of all `$ref` fields to label them as not required for
consistency across groups, devices, and other model classes.

Deprecated the following parameters. They will be removed in a future release. If you do not modify
these, there is no change to make.
* `BulkResourceMapper.java`: Renamed to `ScimResourceMapper.java` for use in non-bulk workflows.

* `BaseScimResource.IGNORE_UNKNOWN_FIELDS`: This system property modifies behavior when a JSON
  string is transformed into a Java object. If the JSON value contains extra fields that cannot
  be stored on the object, then an exception will be thrown unless this property is `true` (the
  current default as of 6.0.0). However, as we've stated elsewhere, adding fields to an API response
  is not considered a breaking change by convention. The SCIM standard has done this several times
  recently, such as adding `nextCursor` to a `ListResponse` in RFC 9944. In other words, a client
  written with an old release of the SCIM SDK could have problems parsing valid SCIM responses from
  the future if this property is `false`. To avoid brittle behavior, it is imperative that unknown
  JSON fields are always ignored. Thus, this property will be removed for better interoperability.

* `DateTimeUtils.USE_GMT_CALENDARS`: DateTimeUtils initially used JAX-B for date-time processing,
  mostly for Java 7 support. JAX-B's Calendar objects always used a "GMT+00:00" timezone by default,
  but Calendar objects in Java are much more likely to use UTC instead. Furthermore, UTC was
  designed for date-time synchronization, so it is a better timezone to use for the default region.
  JAX-B was removed in 5.0.0, but GMT support was kept with a system property for legacy uses. For
  consistency, we intend to remove this property, as UTC has been in use by default since 6.0.0.

Added support for applying patch operations that a) do not contain a `path`, and b) also include
nested paths within its `value`. These are not defined by the standard, but are still used by some
SCIM provisioning engines. For example:
```json
{
  "schemas": [ "urn:ietf:params:scim:api:messages:2.0:PatchOp" ],
  "Operations": [ {
    "op": "add",
    "value": {
      "name.givenName": "Melody"
    }
  } ]
}
```

Added a maximum array size threshold for the target of a patch operation. Now, PATCH updates that
would result in over 25,000 elements within an array will throw a `BadRequestException`. This
value is controlled by the `com.unboundid.scim2.common.utils.JsonUtils.maxPatchArraySize` property.

Added a `Path.stream()` method to allow access to elements of a path with the Java Stream API.

## 6.0.0 - 2026-May-11
The UnboundID SCIM SDK has been updated to use version 3 of the Jackson library (this release ships
with v3.1.3). This change aligns the SCIM SDK with HTTP libraries such as Spring Framework 7/Spring
Boot 4, which are moving away from Jackson 2.x. Jackson 2.x can no longer be supported since Jackson
3 contains many backwards-incompatible API changes, design changes, and updated default values. The
most notable updates for applications that use the UnboundID SCIM SDK have been highlighted below:
* `DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES` has been set to `false` by default in
  Jackson 3. This marks a major shift: whenever a JSON representing a resource contains extra
  fields, the unknown fields are now ignored instead of causing exceptions. This behavior is aligned
  with modern API handling, and provides better resilience for applications interacting with
  external APIs that may add new fields over time. The SCIM SDK has been updated to use this new
  setting and will no longer throw exceptions when extra unknown fields are present in JSON objects.

* Jackson exception objects are no longer checked exceptions. In Jackson 2.x, exceptions were based
  on `java.io.IOException`, but in Jackson 3.x, they are based on `java.lang.RuntimeException`. The
  SCIM SDK still highlights places where a `JacksonException` is thrown, but it is no longer
  mandatory to surround these in a try/catch block. These blocks are likely still useful in cases
  when a descriptive error message should be returned.

* Jackson ObjectMappers are now read-only, and their configuration cannot be modified after they
  have been built with `JsonMapper.Builder.build()`. To avoid managing object mappers for SCIM uses,
  always use `JsonUtils.createJsonMapper()` instead of `new ObjectMapper()` when possible. If you
  need to customize the SCIM SDK's object mapper, see `MapperFactory.java`. Note that the previous
  `JsonUtils.createObjectMapper()` is equivalent to the new `createJsonMapper()` method.

* Many Jackson classes have been moved or renamed. `TextNode` objects are now `StringNode`, and
  `JsonProcessingException` objects from Jackson 2.x no longer exist (these can be replaced with
  `JacksonException`). SCIM SDK classes removed or renamed in this release are listed below.


The default values of two configurable SCIM SDK properties have been updated in this release:
* `BaseScimResource.IGNORE_UNKNOWN_FIELDS` is now `true` by default so that unknown JSON fields on
  BaseScimResources are ignored instead of throwing exceptions. This change is intended to align
  with Jackson 3's new default setting for `FAIL_ON_UNKNOWN_PROPERTIES` (referenced above).
* `DateTimeUtils.USE_GMT_CALENDARS` is now `false` so that Calendars use the `UTC` timezone when
  they are initialized from a JSON timestamp. This is intended to provide better default values,
  since it is common to use UTC instead of "GMT+00:00", which complicated equals() checks in tests.
* To restore the previous behavior of these properties (not recommended), update the value(s) of the
  "com.unboundid.scim2.common.BaseScimResource.ignoreUnknownFields" and/or
  "com.unboundid.scim2.common.utils.DateTimeUtils.useGMTCalendars" system properties, or add one of
  the following lines of code to your project:
```
BaseScimResource.IGNORE_UNKNOWN_FIELDS = false;
DateTimeUtils.USE_GMT_CALENDARS = true;
```

&nbsp;

Removed the `com.unboundid.scim2.server.PATCH` annotation class from scim2-sdk-server, which was
deprecated in 5.1.0. Applications should use the `jakarta.ws.rs.PATCH` annotation instead.

Removed several fields in the `MapperFactory` class that were deprecated in 5.1.0. Customizations
should be appended to the `JsonMapper.Builder` object as described by the class-level Javadoc.

Renamed `JsonProcessingExceptionMapper.java` to `JacksonExceptionMapper.java` to reflect the new
naming convention in Jackson.

Removed `throws ScimException` from several methods which no longer threw them. Note that the SCIM
SDK still defines this and its subclasses as a checked exception, so this was not changed like
Jackson exceptions were. ScimExceptions generally indicate failure cases that should be explicitly
handled, such as invalid client requests.

DateDeserializer's implementation is now based on CalendarDeserializer. The most notable change is
that DateDeserializer now supports UNIX timestamp values.

## v5.1.0 - 2026-May-11
Added support for bulk operations, requests, and responses as defined by the SCIM standard. To get
started with implementing bulk request support for client or server applications, see the
documentation in the `BulkRequest.java` class, which provides a comprehensive overview of how bulk
operations are defined and utilized in the SCIM standard. It also includes notes on how to interface
with the new classes, general structures for handling bulk data, useful utility methods, and more.

Updated Jackson to 2.21.3.

Updated `ErrorResponse.java` to print attributes in an order that is more consistent with the
example JSON objects presented in RFC 7644. Now, `status` is the last attribute printed.

Added new `ContentTooLargeException` and `RateLimitException` classes corresponding to the HTTP 413
and HTTP 429 status codes.

Added new `status()` and `statusInt()` method to all exception types. For example, to obtain a
string of `"400"` corresponding to `400 BAD REQUEST`, use `BadRequestException.status()`.

Simplified patch processing by adding `applyToResource()` on the `PatchRequest` and `PatchOperation`
classes. These are an improvement over the existing `apply()` variants, which require passing in
`ObjectNode` or `GenericScimResource` instances. Conversely, the new methods accept any ScimResource
object, which is useful since SCIM patch updates almost always target a SCIM resource. For example:
```
// Before:
UserResource user = getUser();
GenericScimResource genericUser = user.asGenericScimResource();
patchRequest.apply(genericUser);
UserResource updatedUser =
    JsonUtils.nodeToValue(genericUser.getObjectNode(), UserResource.class);

// New in 5.1.0:
UserResource user = getUser();
UserResource updatedUser = patchRequest.applyToResource(user);
```
The existing `apply()` methods are not deprecated and may still be used.

Added a system property that can use the UTC timezone when converting ISO timestamps from JSON data
into Calendar objects. The "GMT+00:00" timezone is still the default. The value may also be updated
directly via the public `DateTimeUtils.USE_GMT_CALENDARS` variable. Note that existing properties,
`BaseScimResource.IGNORE_UNKOWN_FIELDS` and `PatchOperation.APPEND_NEW_PATCH_VALUES_PROPERTY`,
have been updated so that they can be toggled by a Java system property as well. This allows
changing these values without requiring a code change. Note that if the system property value is
changed at runtime, a restart is required for the change to take effect.

Deprecated the `com.unboundid.scim2.server.PATCH` annotation class. At the time this class was
written, JAX-RS did not support a PATCH annotation like it did for other HTTP methods. Now, the
`jakarta.ws.rs.PATCH` is a better choice that should be used instead.

Deprecated getters and setters in the `MapperFactory.java` class. In the upcoming Jackson 3 release,
many of the referenced classes (e.g., `SerializationFeature.java`) have been renamed. The
MapperFactory now supports an alternate scheme for adding customizations with the `createBuilder()`
method. This provides access to a `JsonMapper.Builder` object that can directly take customizations.
If your application does not make customizations to the SCIM SDK's object mapper instance, then
there is no change required. See the class-level documentation of `MapperFactory` for more info.

Added new convenience methods to `Meta.java` that accept UNIX timestamps and string location values
to simplify interaction with other data types. Note that UNIX timestamps will use the UTC timezone.

Added an `EMPTY_CURSOR` value to `ApiConstants.java`. This may be used for better code readability
when evaluating empty cursors in a null-safe manner.

## v5.0.0 - 2025-Dec-15
For consistency with other open source Ping Identity software, the UnboundID SCIM 2 SDK for Java is
now available under the terms of the Apache License (version 2.0). For legacy compatibility, the
SCIM SDK is still available under the terms of the GPL v2, LGPL v2.1, and UnboundID Free Use
licenses.

Removed the `ListResponse(java.util.Map)` constructor, as well as the
`BaseScimResource#addExtensionValue` methods. These were deprecated in 4.1.0.

Updated the following dependencies:
* Jackson: 2.19.2 -> 2.20.0
* Jersey: 3.1.10 -> 3.1.11

Removed the "Jakarta XML Binding API" dependency (also known as JAX-B) from scim2-sdk-common. Now,
the common library's only dependency is Jackson. `jakarta.xml.bind-api` was previously used for
timestamp conversions during serialization and deserialization, but the SCIM SDK has been updated to
rely on libraries provided with Java SE instead. A new `DateTimeUtils.parse(long)` method has been
added, but the API of the `DateTimeUtils` class has remained unchanged otherwise. Existing projects
that upgrade to this version of the library should not require any changes.

Updated the definition of the `Member` class so that `$ref` is no longer a `required` attribute,
since it is a reflection of the `value` parameter and is sometimes set to `null` in practice.

Fixed an issue with SearchRequestBuilder where it was possible for the parser to hang if a list
response contained undefined attributes.

Updated "remove" patch operations to validate paths when objects are created. Previously, paths were
only validated when operations were applied. This behavior is specific to non-standard remove
operations that set a `value` field, and does not affect most patch operations.

Added support for [RFC 9865](https://datatracker.ietf.org/doc/html/rfc9865), which is an update to
the SCIM 2 standard that defines an alternate cursor-based type of API pagination. This allows SCIM
services to offer an alternative means of returning more results, which is ideal for services that
cannot feasibly implement index-style pagination. This update includes new helper methods,
exception types, documentation, and updates to existing classes that now interface with cursors.
Note that these updates are backward compatible with older API calls, so there are no changes
required for applications that do not require cursor-based pagination. For more background, see the
documentation for the new `PaginationConfig` class, the `ListResponse` class, and the RFC itself.

## v4.1.0 - 2025-Oct-06
Added new methods to the Path class to simplify certain usages and make interaction, especially
instantiation, less verbose. These include:
* Creation of simple attributes (e.g., `username`) previously had to be performed with
  `Path.root().attribute("userName")`, but can now be done with `Path.of("userName")`. Note that
  this may only be used for simple, top-level attributes that are typically hard-coded.
* For fetching the last element in a path, library calls such as
  `path.getElement(path.size() - 1)` can now be shortened to `path.getLastElement()`.

Updated the documentation of the Path class to elaborate on the definition of an attribute path, as
well as provide examples for how to interface with the class.

Simplified integration with the `scim2-sdk-client` library by updating subclasses of
`RequestBuilder` to always provide `GenericScimResource` objects for JSON payloads. In previous
releases, applications needed to use the right JSON properties in the environment so that the client
library would send proper JSON when issuing HTTP requests. This update to the client library places
the responsibility for serialization on the SCIM SDK itself, and reduces the number of HTTP client
configuration properties to set within your application. If you have added custom HTTP configuration
to your project specifically for the SCIM SDK, you may be able to remove some properties.

Updated the following dependencies:
* Jackson: 2.19.2

Added a new `ForbiddenException.sensitive()` method to simplify the creation of a `403 FORBIDDEN`
exception for a client that has entered potentially-sensitive information via URL query parameters.
This exception encourages SCIM clients to re-issue these requests as a POST search request that is
less susceptible to leaking this information from web browsers or log data.

Deprecated the `BaseScimResource#addExtensionValue` methods, since they allowed creating schema
extension attributes whose values are arrays instead of objects. Since this is a form that is not
used in practice, these methods will be removed in a future release.

Fixed an issue where deserialization of `ListResponse` objects could result in `ClassCastException`
errors if an application tried to use fields stored in the `Resources` array. Now, the SCIM SDK
supports these conversions (via Jackson `TypeReference` objects). See the class-level Javadoc of
ListResponse for more information. As a result of this change, the map-based constructor,
`com.unboundid.scim2.common.messages.ListResponse.ListResponse(java.util.Map)`, is now deprecated
and will be removed in a future release.

Updated documentation for `GroupResource` and `Group` to highlight the distinction between the
classes, as well as provide examples of how they may be used. GroupResource represents a group
object/entity, whereas a `Group` is a subfield on a user resource (like `Email`). The documentation
for `UserResource` was also updated.

Added support for non-standard group membership patch remove requests that contain a value. An
example JSON for this request type is shared below:
```json
    {
      "schemas": [ "urn:ietf:params:scim:api:messages:2.0:PatchOp" ],
      "Operations": [{
        "op": "remove",
        "path": "members",
        "value": {
          "members": [{
            "value": "2819c223-7f76-453a-919d-413861904646"
          }]
        }
      }]
    }
```
RFC 7644 states that remove operations do not have a `value`. Nevertheless, some SCIM services
mandate the use of such a field to process group membership operations. To help interface with these
type of APIs, `PatchOperation` has new `setRemoveOpValue` and `getRemoveMemberList` methods. This
change includes support for applying these operations, where the SCIM SDK will transform the above
request into the one shown below. For more details, see `PatchOperation#setRemoveOpValue(JsonNode)`.
Note that this request cannot be created with `PatchOperation#create` for backward compatibility.
```json
    {
      "schemas": [ "urn:ietf:params:scim:api:messages:2.0:PatchOp" ],
      "Operations": [{
        "op": "remove",
        "path": "members[value eq \"2819c223-7f76-453a-919d-413861904646\"]"
      }]
    }
```

The `PatchRequest` and `PatchOperation` classes have been updated so that they are no longer `final`
and may be extended if desired.

Added a new variant of `GroupResource#setMembers` that allows specifying members individually so
that arguments no longer need to be wrapped in a list.

## v4.0.0 - 2025-Jun-10
Removed support for Java 11. The UnboundID SCIM 2 SDK now requires Java 17 or a later release.

Updated the following dependencies:
* Jackson: 2.18.3
* Jakarta RS: 4.0.0
* Jersey: 3.1.10

Updated the default behavior for ADD patch requests with value filters (e.g.,
`emails[type eq "work"].display`). The SCIM SDK will now target existing values within the
multi-valued attribute. For more background on this type of patch request, see the release notes for
the 3.2.0 release where this was introduced (but not made the default). To restore the old behavior,
set the following property in your application:
```
PatchOperation.APPEND_NEW_PATCH_VALUES_PROPERTY = true;
```

Updated `SearchRequestBuilder` to be more permissive of ListResponses with non-standard attribute
casing (e.g., if a response includes a `"resources"` array instead of `"Resources"`).

Updated the class-level documentation of `SearchRequest` to provide more background about how
searches are performed in the SCIM standard.

Added a new property that allows ignoring unknown fields when converting JSON text to Java objects
that inherit from `BaseScimResource`. This behaves similarly to the `FAIL_ON_UNKNOWN_PROPERTIES`
setting from the Jackson library, and allows for easier integration with SCIM service providers
that include additional non-standard data in their responses. To enable this setting, set the
following property in your application code:
```
BaseScimResource.IGNORE_UNKNOWN_FIELDS = true;
```

Fixed an issue with methods that interface with schema extensions such as
`BaseScimResource.getExtensionValues(String)`. These accepted paths as a string, but previously
performed updates to the extension data incorrectly.

Simplified the implementation of the StaticUtils#toLowerCase method. This had an optimization for
Java versions before JDK 9 that was especially beneficial for the most common case of handling ASCII
characters. Since JDK 9, however, the String class has been updated so that the class is backed by a
byte array as opposed to a character array, so it is more optimal to use the JDK's implementation
directly while handling null values.

Previous releases of the SCIM SDK set many classes as `final` to encourage applications to follow
strict compliance to the SCIM standard. However, this also makes it difficult to integrate with
services that violate the standard. An example of this is a SCIM error response that contains extra
fields in the JSON body. To help accommodate these integrations, the SCIM SDK has been updated so
that several model classes are no longer `final`, allowing applications to `extend` them if needed.
The following classes were updated:
* scim2-sdk-client builder classes such as `CreateRequestBuilder.java`
* `ErrorResponse.java`
* `GenericScimResource.java`
* `ListResponse.java`
* `Meta.java`
* `SearchRequest.java`

Updated the `Meta` class so that its setters may be chained together with the builder pattern (e.g.,
`new Meta().setResourceType("User").setVersion("version")`). A new class-level Javadoc describing
this attribute has been added, and explains how the new pattern may be used.

Added a new variant of `SearchRequestBuilder.filter()` that accepts a `Filter` object directly. This
simplifies calls such as `builder.filter(filterObj.toString())` to `builder.filter(filterObj)`. If
you have any calls that pass in the `null` keyword, they may be updated to `filter((String) null)`
to address compilation errors.

Updated the filter documentation to provide more details, particularly with regard to AND, OR, and
complex filters. The method Javadocs have also been updated to point to relevant classes for more
information. For example, the documentation for `Filter.eq()` now includes a link to the
`EqualFilter` class documentation.

Created new `Filter.complex()` methods that will create a complex value filter. This is equivalent
to the existing `Filter.hasComplexValue()` methods, but with a less ambiguous name. The existing
`hasComplexValue` methods are not deprecated and may still be used.

Removed the deprecated `ScimDateFormat` class, which makes use of deprecated Jackson APIs. The
`DateTimeUtils` class has been responsible for timestamp conversions between JSON strings and Java
objects from 2.3.0 onwards.

## v3.2.0 - 2024-Dec-04
Fixed an issue where `AndFilter.equals()` and `OrFilter.equals()` could incorrectly evaluate to
true.

Updated Jackson dependencies to 2.17.2.

Added better customization of the MapperFactory. The
[MapperFactory](scim2-sdk-common/src/main/java/com/unboundid/scim2/common/utils/MapperFactory.java)
class can be used to customize the behavior of the SDK when it converts JSON strings to Java
Objects, and vice versa. This release now supports overriding the `JsonUtils.createObjectMapper()`
method to allow for the addition of custom serializers and deserializers. See the class-level
Javadoc of `MapperFactory` for more information on how to accomplish this.

Added a property that allows ADD patch operations with value filters to target an existing value.
For example, consider the following patch request. This request aims to add a `display` field on a
user's work email.
```json
{
  "schemas": [ "urn:ietf:params:scim:api:messages:2.0:PatchOp" ],
  "Operations": [
    {
      "op": "add",
      "path": "emails[type eq \"work\"].display",
      "value": "apollo.j@example.com"
    }
  ]
}
```
When the new behavior is configured, this operation will search the resource for an existing "work"
email and add a `"display": "apollo.j@example.com"` field to that email. This behavior allows for
better integration with SCIM provisioners that send individual requests such as
`emails[type eq "work"].display` followed by `emails[type eq "work"].value`, which are intended to
target the same email. To use this behavior, toggle the property by adding the following Java code
in your application:
```
PatchOperation.APPEND_NEW_PATCH_VALUES_PROPERTY = false;
```
The default value of `APPEND_NEW_PATCH_VALUES_PROPERTY` is `true`, which will always add a new
value (i.e., email) on the multi-valued attribute instead of updating an existing value/email.
This matches the behavior of the SDK since the 3.0.0 release.

&nbsp;

Refreshed the documentation of the `GenericScimResource` class to provide better insight on how it
can be used to define resource types for objects that don't have a strongly defined schema. The
class-level Javadoc describes how to interface with the object effectively, and the methods now
provide clearer examples of how they can be used.

Updated the class-level documentation of `ListResponse` to provide more background about the
resource type and how to interface with the object.

Updated the `ListResponse` class to prevent deserialization errors when the `Resources` array is
`null`. This is now permitted when `totalResults` and/or `itemsPerPage` is set to 0.
[RFC 7644 Section 3.4.2](https://datatracker.ietf.org/doc/html/rfc7644#section-3.4.2)
explicitly states that the `Resources` array may be null when `totalResults` is 0, so the SCIM SDK
will no longer throw deserialization exceptions when processing JSON of this form.

## v3.1.0 - 2024-Jun-25
Updated all classes within the UnboundID SCIM 2 SDK to utilize `@Nullable` and `@NotNull`
annotations for all non-primitive input parameters, member variables, and return values. These
annotations provide additional context on the nullability of certain values when working with the
SDK, and the annotations will also appear in the Javadocs. Note that the fully-qualified class names
of the annotations take the form of `com.unboundid.scim2.common.annotations.Nullable`.

Resolved an issue with replace operations that set the `value` field to an empty array. When these
operations are applied, the SCIM SDK now clears all matching values of the targeted multi-valued
attribute. If the `path` of the replace operation does not have a filter, then the multi-valued
attribute will be deleted from the resource.

## v3.0.0 - 2023-Oct-03
Removed support for Java 8. The UnboundID SCIM 2 SDK now requires Java 11 or a later release.

Migrated `javax.*` namespaces to use Jakarta EE. Since Oracle has given stewardship of the Java EE
project to Eclipse, this change facilitates the usage of these libraries under the Jakarta name,
which provides better integration with projects such as Spring Boot 3.0. If your project uses
components from JAX-RS or Jersey related to the SCIM SDK, then these references must be updated to
match the new method definitions. For example, any code that creates a
`javax.ws.rs.client.WebTarget` before passing it to the SCIM SDK will need to provide a
`jakarta.ws.rs.client.WebTarget` instead. To support this change, the following project dependencies
were also upgraded:
* Updated `javax.xml.bind-api` to `jakarta.xml.bind-api` version 4.0.1
* Updated `javax.ws.rs-api` to `jakarta.ws.rs-api` version 3.1.0
* Updated `javax.annotation-api` to `jakarta.annotation-api` version 2.1.1
* Updated Jersey from 2.39.1 to 3.1.3

Overhauled many of the class-level Javadocs in the scim2-sdk-common package. This provides better
descriptions for SCIM entities, SDK-specific constructs (e.g., `ScimResource`), and more background
on SCIM conventions such as filtering. The new documentation also provides better descriptions for
how certain classes in the SDK should be used, such as the `Filter` class.

Added new constructors for some exception types involving the `scimType` field. This field is empty
in many cases, so these new constructors set the `scimType` value to be `null` with the goal of
simplifying the process of creating exceptions.

Added support for patch operations of type ADD that contain a value selection filter in the path,
e.g., `emails[type eq "work"].value`. This type of request is used by some SCIM service providers to
append extra data for multi-valued attributes such as `emails` or `addresses`.

Removed deprecated methods in PatchOperation.java and GenericScimResource.java that utilized
multi-valued boolean arrays.

## v2.4.0 - 2023-Jul-28
Fixed an issue with PatchOperations that prevented setting the `value` field to an empty array. The
constructor would previously reject this kind of operation with a BadRequestException.

Added a variety of methods for providing multi-valued parameters directly into a method without
needing to wrap the arguments into a List. For example, setting a single email on a UserResource used
to be done with `user.setEmails(Collections.singletonList(email))`, but this can now be shortened to
`user.setEmails(email)`. Note that the existing methods are still available and have not been
deprecated. Other examples include `BaseScimResource.setSchemaUrns()`,
`GenericScimResource.addStringValues()`, `PatchOperation.addDoubleValues()`, and the `PatchRequest`
constructor.

Updated the schema URNs field of `BaseScimResource` to use a `LinkedHashSet` instead of a generic
`HashSet`. This allows for a SCIM resource with multiple schema URNs to have a predictable order
when the resource is deserialized into JSON.

Deprecated methods of the form `addBooleanValues()` and `getBooleanValueList()` on the
`GenericScimResource` and `PatchOperation` classes. These methods provided an interface for
so-called "multi-valued boolean arrays", but boolean data is always single-valued in nature.
Updating a boolean value should always be done with a `replace` operation type rather than an `add`.

Fixed an issue where `AttributeDefinition.toString()` would not print the mutability of an
attribute.

Added a `type` field to the `Member` class as defined by RFC 7643 section 8.7.1.

Fixed an issue with the attribute definitions of the `members` field of a GroupResource. The
attribute definitions now indicate that the sub-attributes of `members` are all immutable.

Fixed an issue where calling `ObjectMapper.copy()` failed for object mappers that were created with
`JsonUtils.createObjectMapper()`.

## v2.3.8 - 2023-05-17
Updated the deserialized form of ListResponse objects so that the `itemsPerPage` and `startIndex`
fields are listed at the top with `totalResults`. This matches the form of ListResponses shown in
RFC 7644.

Updated the PatchOperation class to accept operation types where the first letter is capitalized,
e.g., `"Add"`. This makes the SDK more permissive of operation types that violate RFC 7644, which
is a known problem with Azure Active Directory as a SCIM client.

Updated the Jackson and jackson-databind dependencies to 2.14.2.

Updated the jersey dependency to 2.39.1 to address a `ClassCastException` error.


## v2.3.7 - 2021-09-07
Added ParserOptions class, which may be used to extend the set of characters allowed in filtered
attribute names.

Updated the TestNG dependency to 7.4.0 and corrected its scope from the default 'compile' to 'test'.


## v2.3.6 - 2021-06-11
Bump jackson-databind from 2.10.2 to 2.10.5.1.


## v2.3.5 - 2020-08-23
Update the Guava dependency to 29.0-jre, which addresses latest known potential security issues.


## v2.3.4 - 2020-06-08
Fix possible template variable injection within search parameters and returned resource location URLs.


## v2.3.3 - 2020-03-17
[Unused release version]


## v2.3.2 - 2019-10-04
Updated the jackson-databind dependency to 2.9.10, which addresses latest known potential security issues.


## v2.3.1 - 2019-08-16
Updated the jackson-databind dependency to 2.9.9.3, which addresses a number of potential security issues.


## v2.3.0 - 2019-08-05
The SCIM 2 DateTime handling code has been updated to rely on xsd:dateTime code provided by JAXB rather than on Jackson APIs that are deprecated as of version 2.9.x. A DateTimeUtils class has been added to perform conversions between SCIM 2 DateTime strings and Java Date and Calendar objects. The ScimDateFormat class is now deprecated and should not be used.

The Version class is no longer generated at build time for each module, and is now only generated for scim2-sdk-common. Because all other modules include scim2-sdk-common as a dependency, the Version class will continue to be available for all modules. This should eliminate duplicate class warnings when the SCIM 2 SDK is included in projects built using (for example) the Maven Shade Plugin.

A GroupResource POJO class is now provided for working with SCIM Group resources.

The `ListResponse#getTotalResults()` method has been updated to return a value of type int rather than long.

Changed the mutability value of the UserResource groups attribute to 'readOnly' for conformance with RFC 7643.


## v2.2.2 - 2019-06-24
Updated the Jackson dependencies to 2.9.9, which addresses a potential security issue found in earlier versions of that library.


## v2.2.1 - 2019-03-11
Updated the jackson-databind dependency to 2.7.9.5, which addresses a number of security issues found in earlier versions of that library.

Maven POM changes: Removed unused dependencies, declared previously implicit dependencies, declared 'test' scope as appropriate, and added a dependencyManagement section to the scim2-parent POM.

Fixed an issue with `GenericScimResource.replaceValue(String, Date)` wrapping date values in double quotes.


## v2.2.0 - 2018-05-21
Updated ErrorResponse to serialize its "status" field as a JSON string rather than as a number for compliance with RFC 7644. Deserialization of this field is backwards compatible and will accept either a number or a string. Clients expecting the "status" field as a JSON string (including older SCIM 2 SDK clients) will need to be updated for compatibility.


## v2.1.3 - 2017-11-29
Fixed several issues around binary attribute handling.


## v2.1.2 - 2017-08-09
Fixed a SCIM issue to restore the use of the implicit "value" sub-attribute in filters to reference specific values of simple multi-valued attributes


## v2.1.1 - 2017-02-13
Allow replacement of singular value using a value filter if the value filter uses the special-case "value" path.

Added ability to change "accept" and "content-type" headers in the SCIM client.

Fixed the handling of sub-attribute paths in the excludedAttributes parameter.

PUT requests will now replace the value of a caseExact attribute whose only change is to case.

Updated the EmailValidationRequest and TelephonyValidationRequest for compatibility with Data Governance Broker 6.0.1.0.


## v2.0.4 - 2016-09-26
Changed unboundid URNs to pingidentity.

Add exception class for 405 Method Not Allowed exceptions, and corrected some exception mapping issues.

Fixed a couple filtering and search issues.

Make sure the Response is always closed after a SCIM operation.

## v1.2.9 - 2016-07-08
Initial Public Release
