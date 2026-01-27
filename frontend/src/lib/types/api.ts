export type Resources =
	| 'users'
	| 'sessions'
	| 'threads'
	| 'answers'
	| 'articles'
	| 'communities'
	| 'reports'
	| 'images';

export type Roles = 'USER' | 'ADMIN' | 'ROOT-ADMIN' | 'BLOCKED';
export type Languages = 'es' | 'en';

export type ResourceLink<
	Type extends Resources = Resources,
	ID extends string = string
> = `${`/${string}` | ''}/api/${Type}/${ID}`;

export type Paginated<T> = {
	_links?: {
		prev?: URL;
		next?: URL;
	};
	results: T[];
};

export type Session = {
	session: string;
	refresh: string;
};

export type Entity<T extends Resources> = {
	self: ResourceLink<T>;
};

export type User = Entity<'users'> & {
	email: string;
	language: Languages;
	rank: number;
	admin: boolean;
	blocked: boolean;
	image: ResourceLink<'images'>;
	threads: ResourceLink<'threads'>;
};

export type Thread = Entity<'threads'> & {
	id: number;
	title: string;
	body: string;
	created_at: string;
	meta: ResourceLink<'threads', `${Thread['id']}/metadata`>;
	user: ResourceLink<'users'>;
	answers: ResourceLink<'answers'>;
	community?: ResourceLink<'communities'>;
	correct?: ResourceLink<'answers'>;
	images: ResourceLink<'images'>[];
	tags: string[];
};

export type ThreadMetadata = {
	answers: number;
	closed: boolean;
};

export type Answer = Entity<'answers'> & {
	id: number;
	body: string;
	created_at: string;
	meta: ResourceLink<'answers', `${Answer['id']}/metadata`>;
	user: ResourceLink<'users'>;
	parent: ResourceLink<'threads'>;
	answers: ResourceLink<'answers'>;
	images: ResourceLink<'images'>[];
};

export type AnswerMetadata = {
	upvotes: number;
	answers: number;
};

export type Article = Entity<'answers'> & {
	id: number;
	title: string;
	body: string;
	created_at: string;
	user: ResourceLink<'users'>;
	community: ResourceLink<'communities'>;
	images: ResourceLink<'images'>[];
	tags: string[];
};

export type Community = Entity<'communities'> & {
	name: string;
	description: string;
	tags: string[];
	meta: ResourceLink<'communities', `${Community['name']}/metadata`>;
	admin: ResourceLink<'users'>;
	image: ResourceLink<'images'>;
	threads: ResourceLink<'threads'>;
	articles: ResourceLink<'articles'>;
};

export type CommunityMetadata = {
	followers: number;
	threads: number;
	articles: number;
};

export type Report = Entity<'reports'> & {
	id: number;
	type: 'threads' | 'answers' | 'articles';
	status: 'open' | 'approved' | 'rejected';
	body: string;
	created_at: string;
	resource: ResourceLink<Report['type']>;
	user: ResourceLink<'users'>;
};
