/*
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements.  See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership.  The ASF licenses this file
 * to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 * with the License.  You may obtain a copy of the License at
 *
 *   http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an
 * "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 * KIND, either express or implied.  See the License for the
 * specific language governing permissions and limitations
 * under the License.
 */
package org.apache.maven.plugin.compiler;

import javax.lang.model.SourceVersion;

/**
 * A Java version number. This is similar to the stdandard {@link SourceVersion} enumeration,
 * except that it is not limited to the range of values known by the JVM on which Maven is running.
 * A forked compiler may support a release for which that JDK has no {@link SourceVersion} constant.
 *
 * @param feature the Java feature number, or zero for the base directory of a multi-release build
 */
record JavaRelease(int feature) implements Comparable<JavaRelease> {
    /**
     * Key for the base directory when scanning existing class files.
     */
    static final JavaRelease BASE = new JavaRelease(0);

    /**
     * Key for grouping source roots without an explicit release.
     */
    static final JavaRelease LATEST = from(SourceVersion.latest());

    /**
     * Creates a new record for a Java release.
     *
     * @param feature the Java feature version number
     */
    JavaRelease(int feature) {
        if (feature < 0) {
            throw new UnsupportedVersionException("Invalid version number: " + feature);
        }
        this.feature = feature;
    }

    /**
     * Converts a version from the Java tools API to its feature number.
     */
    static JavaRelease from(SourceVersion version) {
        String name = version.name(); // TODO: use runtimeVersion() after upgrading to Java 18.
        return new JavaRelease(Integer.parseInt(name.substring(name.lastIndexOf('_') + 1)));
    }

    /**
     * Parses a Java version number.
     * For Java 8, the version shall be "8", not "1.8".
     *
     * @param version the version to parse, or null or empty if none
     * @return the parsed release, or {@code null} if none
     * @throws UnsupportedVersionException if the version string cannot be parsed
     */
    static JavaRelease parse(String version) {
        if (version == null || version.isBlank()) {
            return null;
        }
        try {
            return new JavaRelease(Runtime.Version.parse(version).feature());
        } catch (IllegalArgumentException e) {
            throw new UnsupportedVersionException("Illegal version number: \"" + version + '"', e);
        }
    }

    /**
     * Compares this version with another version for order.
     *
     * @param other the other version to compare to
     * @return negative if the version is before {@code other}, positive if after, or 0 if equal
     */
    @Override
    public int compareTo(JavaRelease other) {
        return Integer.compare(feature, other.feature);
    }

    /**
     * {@return the value for the {@code --release} option}
     * This is also the directory name in {@code META-INF/versions/}.
     */
    @Override
    public String toString() {
        return Integer.toString(feature);
    }
}
