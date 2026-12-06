/*
 * Copyright © 2024-2026 Lolaf.org
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.lolaf.it.library;

import lombok.RequiredArgsConstructor;

/** Greets people in the language they ask for. */
@RequiredArgsConstructor
public class Greeter {

    private final Phrasebook phrasebook;

    /**
     * @param recipient who is greeted
     * @param language an ISO 639 code
     * @return the greeting, opened with the phrasebook's word for that language
     */
    public Greeting greet(String recipient, String language) {
        return new Greeting(recipient, phrasebook.salutation(language) + " " + recipient);
    }
}
