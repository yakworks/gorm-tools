/*
* Copyright 2026 Yak.Works - Licensed under the Apache License, Version 2.0 (the "License")
* You may obtain a copy of the License at http://www.apache.org/licenses/LICENSE-2.0
*/
package yakworks.rally.orgs.model

import org.codehaus.groovy.util.HashCodeHelper

import gorm.tools.repository.model.RepoEntity
import grails.compiler.GrailsCompileStatic
import grails.persistence.Entity
import yakworks.security.gorm.model.AppUser

@Entity
@GrailsCompileStatic
class UserOrg implements RepoEntity<UserOrg>, Serializable {

    AppUser user
    Org org
    OrgType orgType

    static mapping = {
        version false
        id composite: ['user', 'org']
        user column: 'userId'
        org column: 'orgId'
        orgType column: 'orgTypeId', enumType: 'identity'
    }

    @Override
    boolean equals(Object other) {
        if (other == null) return false
        if (this.is(other)) return true
        if (other instanceof UserOrg) {
            return other.userId == userId && other.orgId == orgId
        }
        return false
    }

    @Override
    int hashCode() {
        int hashCode = HashCodeHelper.initHash()
        if (userId) hashCode = HashCodeHelper.updateHash(hashCode, userId)
        if (orgId) hashCode = HashCodeHelper.updateHash(hashCode, orgId)
        hashCode
    }

}
