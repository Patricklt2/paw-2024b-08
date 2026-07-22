export type Resources =
	| ''
	| 'users'
	| 'sessions'
	| 'threads'
	| 'answers'
	| 'articles'
	| 'communities'
	| 'reports'
	| 'images'
	| 'tags';

export type Roles = 'USER' | 'ADMIN' | 'ROOT_ADMIN' | 'BLOCKED';
export type Languages = 'es' | 'en';

export type ResourceLink<
	Type extends Resources = Resources,
	ID extends string = string
> = `${`/${string}` | ''}/api/${Type}${`/${ID}` | `?${string}` | ''}`;

export type Paginated<T> = {
	_links?: {
		prev?: ResourceLink;
		next?: ResourceLink;
	};
	results: T[];
};

export type Root = {
	links: {
		thread: ResourceLink<'threads'>;
		answer: ResourceLink<'answers'>;
		article: ResourceLink<'articles'>;
		user: ResourceLink<'users'>;
		community: ResourceLink<'communities'>;
		report: ResourceLink<'reports'>;
		image: ResourceLink<'images'>;
		tag: ResourceLink<'tags'>;
	};
};

export type Session = {
	session: string;
	refresh: string;
	link: ResourceLink<'users'>;
};

export type Entity<T extends Resources> = {
	self: ResourceLink<T>;
};

export type UserLinks = Entity<'users'> & {
	threads: ResourceLink<'threads'>;
	image: ResourceLink<'images'>;
	pfp: ResourceLink<'images'>;
};

export type User = {
	username: string;
	language: Languages;
	rank: number;
	admin: boolean;
	blocked: boolean;
	links: UserLinks;
};

export type TagLinks = Entity<'tags'> & {
	threads: ResourceLink<'threads'>;
};

export type Tag = {
	tag: string;
	links: TagLinks;
};

export type ThreadLinks = Entity<'threads'> & {
	meta: ResourceLink<'threads', `${Thread['id']}/metadata`>;
	user: ResourceLink<'users'>;
	answers: ResourceLink<'answers'>;
	community?: ResourceLink<'communities'>;
	correct?: ResourceLink<'answers'>;
	images: ResourceLink<'images'>[];
	tags: ResourceLink<'tags'>[];
};

export type Thread = {
	id: number;
	title: string;
	body: string;
	created_at: string;
	links: ThreadLinks;
};

export type ThreadMetadata = {
	answers: number;
	closed: boolean;
};

export type AnswerLinks = Entity<'answers'> & {
	meta: ResourceLink<'answers', `${Answer['id']}/metadata`>;
	user: ResourceLink<'users'>;
	parent: ResourceLink<'threads'>;
	upvote: ResourceLink<'answers', `${Answer['id']}/upvote`>;
	answers: ResourceLink<'answers'>;
	images: ResourceLink<'images'>[];
};

export type Answer = {
	id: number;
	body: string;
	created_at: string;
	links: AnswerLinks;
};

export type AnswerMetadata = {
	upvotes: number;
	answers: number;
};

export type ArticleLinks = Entity<'articles'> & {
	user: ResourceLink<'users'>;
	community: ResourceLink<'communities'>;
	images: ResourceLink<'images'>[];
	tags: ResourceLink<'tags'>[];
};

export type Article = {
	id: number;
	title: string;
	body: string;
	created_at: string;
	links: ArticleLinks;
};

export type CommunityLinks = Entity<'communities'> & {
	meta: ResourceLink<'communities', `${Community['name']}/metadata`>;
	admin: ResourceLink<'users'>;
	image: ResourceLink<'images'>;
	threads: ResourceLink<'threads'>;
	articles: ResourceLink<'articles'>;
	tags: ResourceLink<'tags'>[];
	subscriptions: ResourceLink<'communities', `${Community['name']}/subscriptions`>;
};

export type Community = {
	name: string;
	description: string;
	links: CommunityLinks;
};

export type CommunityMetadata = {
	followers: number;
	threads: number;
	articles: number;
};

export type ReportLinks = Entity<'reports'> & {
	resource: ResourceLink<Report['type']>;
	user: ResourceLink<'users'>;
};

export type Report = {
	id: number;
	type: 'threads' | 'answers' | 'articles';
	status: 'open' | 'approved' | 'rejected';
	body: string;
	created_at: string;
	links: ReportLinks;
};
