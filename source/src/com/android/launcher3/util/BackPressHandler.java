/*
 * Copyright (C) 2023 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.android.launcher3.util;

/**
 * Opensung universal-port replacement for the API 33+ framework OnBackAnimationCallback.
 * Allows a callback to declare whether it handles back, while working on Android 12+.
 */
public interface BackPressHandler {
    default boolean canHandleBack() {
        return true;
    }

    void onBackInvoked();

    default void onBackStarted() {}
    default void onBackProgressed(float progress) {}
    default void onBackCancelled() {}
}
