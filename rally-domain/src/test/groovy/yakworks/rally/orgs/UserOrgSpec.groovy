package yakworks.rally.orgs

import spock.lang.Specification
import yakworks.rally.config.OrgProps
import yakworks.rally.orgs.model.Contact
import yakworks.rally.orgs.model.Location
import yakworks.rally.orgs.model.Org
import yakworks.rally.orgs.model.OrgCalc
import yakworks.rally.orgs.model.OrgFlex
import yakworks.rally.orgs.model.OrgInfo
import yakworks.rally.orgs.model.OrgMember
import yakworks.rally.orgs.model.OrgSource
import yakworks.rally.orgs.model.OrgTag
import yakworks.rally.orgs.model.OrgType
import yakworks.rally.orgs.model.PartitionOrg
import yakworks.rally.orgs.model.UserOrg
import yakworks.security.gorm.model.AppUser
import yakworks.testing.gorm.unit.GormHibernateTest
import yakworks.testing.gorm.unit.SecurityTest

class UserOrgSpec extends Specification implements GormHibernateTest, SecurityTest {

    static entityClasses = [UserOrg, AppUser, Org, OrgSource, OrgTag, Location, Contact, OrgFlex, OrgCalc, OrgInfo, OrgMember, PartitionOrg]

    Closure doWithGormBeans() { { ->
        orgDimensionService(OrgDimensionService)
        orgProps(OrgProps)
    }}

    void "sanity check persist and load"() {
        when:
        Org org = Org.of('uo1', 'User Org', OrgType.Customer).persist(flush: true)
        AppUser user = new AppUser(username: 'uo-user', email: 'uo-user@9ci.com', password: 'test_pass_123').persist(flush: true)
        new UserOrg(user: user, org: org, orgType: OrgType.Customer).persist(flush: true)
        flushAndClear()

        UserOrg found = UserOrg.findWhere(user: AppUser.load(user.id), org: Org.load(org.id))

        then:
        found.user.id == user.id
        found.org.id == org.id
        found.userId == user.id
        found.orgId == org.id
        found.orgType == OrgType.Customer
    }

    void "equals and hashCode follow the composite key"() {
        when:
        Org org = Org.of('uo2', 'User Org 2', OrgType.Division).persist(flush: true)
        Org otherOrg = Org.of('uo3', 'User Org 3', OrgType.Division).persist(flush: true)
        AppUser user = new AppUser(username: 'uo-user2', email: 'uo-user2@9ci.com', password: 'test_pass_123').persist(flush: true)

        UserOrg userOrg = new UserOrg(user: user, org: org, orgType: OrgType.Division)
        UserOrg sameKey = new UserOrg(user: user, org: org, orgType: OrgType.Customer)
        UserOrg differentOrg = new UserOrg(user: user, org: otherOrg, orgType: OrgType.Division)

        then:
        userOrg == sameKey
        userOrg.hashCode() == sameKey.hashCode()
        userOrg != differentOrg
        userOrg != null
    }

}
